//
// Created by WYP on 2019/3/27.
//

#include <fcntl.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include "yp_dlfunc.h"
///通过map文件获取模块导出函数


//////////////////////////////////

////////////////////////////////////////////////////////////////////////////////////////////////
///通过map文件获取模块导出函数
////////////////////////////////////////////////////////////////////////////////////////////////
static uint32_t elfhash(const char *name)
{
    const uint8_t *name_bytes = (const uint8_t *)name;
    uint32_t h = 0, g;

    while (*name_bytes) {
        h = (h << 4) + *name_bytes++;
        g = h & 0xf0000000;
        h ^= g;
        h ^= g >> 24;
    }

    return h;
}
// https://blogs.oracle.com/ali/entry/gnu_hash_elf_sections
static uint32_t gnuhash(const char *name)
{
    const uint8_t *name_bytes = (const uint8_t *)name;
    uint32_t h = 5381;

    while (*name_bytes != 0)
        h += (h << 5) + *name_bytes++; // h*33 + c = h + h * 32 + c = h + h << 5 + c

    return h;
}
//
// symbol
//
static bool is_symbol_global_and_defined(const ElfW(Sym) *s)
{
    //LOGPOS;
    if (ELFW(ST_BIND)(s->st_info) == STB_GLOBAL || ELFW(ST_BIND)(s->st_info) == STB_WEAK)
        return s->st_shndx != SHN_UNDEF;
    return false;
}
static ElfW(Sym) *elfhash_lookup(struct yp_elf_module *m, const char *name)
{
    uint32_t n;
    uint32_t hash = elfhash(name);
    ElfW(Sym) *symtab = m->symtab;
    const char *strtab = m->strtab;
    for (n = m->bucket[hash % m->nbucket]; n != 0; n = m->chain[n]) {
        ElfW(Sym) *s = symtab + n;
        if (strcmp(strtab + s->st_name, name))
            continue;
        if (is_symbol_global_and_defined(s)) {
            return s;

        }
    }
    return NULL;
}

static ElfW(Sym) *gnuhash_lookup(struct yp_elf_module *m, const char *name)
{
    uint32_t n;
    uint32_t hash = gnuhash(name);
    uint32_t h2 = hash >> m->gnu_shift2;
    uint32_t bloom_mask_bits = sizeof(ElfW(Addr)) * 8;
    uint32_t word_num = (hash / bloom_mask_bits) & m->gnu_maskwords;
    ElfW(Addr) bloom_word = m->gnu_bloom_filter[word_num];
    ElfW(Sym) *symtab = m->symtab;
    const char *strtab = m->strtab;

    //LOG_DEBUG("SEARCH %s in %s@%p (gnu)", name, m->name, (void *)m->base);

    // Get_Select_obj_ID against bloom filter
    if ((1 & (bloom_word >> (hash % bloom_mask_bits)) & (bloom_word >> (h2 % bloom_mask_bits))) == 0) {
        //LOG_DEBUG("NOT FOUND %s in %s@%p (gnu)", name, m->name, (void *)m->base);
        return NULL;
    }
    // bloom Get_Select_obj_ID says "probably yes"...
    n = m->gnu_bucket[hash % m->gnu_nbucket];
    if (n == 0) {
        //LOG_DEBUG("NOT FOUND %s in %s@%p (gun)", name, m->name, (void *)m->base);
        return NULL;
    }

    do {
        ElfW(Sym) *s = symtab + n;
        if (((m->gnu_chain[n] ^ hash) >> 1) != 0)
            continue;
        if (strcmp(strtab + s->st_name, name))
            continue;

        __android_log_print(ANDROID_LOG_ERROR,"@@@", "FOUND %s in xx (%p) %zd\n", name, (void *)s->st_value, (size_t)s->st_size);
        if (is_symbol_global_and_defined(s)) {
            //LOG_DEBUG("FOUND %s in %s (%p) %zd", name, m->name, (void *)s->st_value, (size_t)s->st_size);
            return s;
        }
    } while ((m->gnu_chain[n++] & 1) == 0);

    return NULL;
}
ElfW(Sym) *lookup_symbol_in_module(struct yp_elf_module *m, const char *name)
{
    return (m->flags & FLAG_GNU_HASH) ? gnuhash_lookup(m, name) : elfhash_lookup(m, name);
}
/* Returns the size of the extent of all the possibly non-contiguous
 * loadable segments in an ELF program header table. This corresponds
 * to the page-aligned size in bytes that needs to be reserved in the
 * process' address space. If there are no loadable segments, 0 is
 * returned.
 *
 * If out_min_vaddr or out_max_vaddr are not null, they will be
 * set to the minimum and maximum addresses of pages to be reserved,
 * or 0 if there is nothing to load.
 */
static size_t phdr_table_get_load_size(const ElfW(Phdr)* phdr_table, size_t phdr_count,
                                       ElfW(Addr)* out_min_vaddr, ElfW(Addr)* out_max_vaddr)
{
    ElfW(Addr) min_vaddr = UINTPTR_MAX;
    ElfW(Addr) max_vaddr = 0;
    bool found_pt_load = false;
    size_t i;

    for (i = 0; i < phdr_count; ++i) {
        const ElfW(Phdr)* phdr = &phdr_table[i];

        if (phdr->p_type != PT_LOAD)
            continue;

        found_pt_load = true;

        if (phdr->p_vaddr < min_vaddr)
            min_vaddr = phdr->p_vaddr;

        if (phdr->p_vaddr + phdr->p_memsz > max_vaddr)
            max_vaddr = phdr->p_vaddr + phdr->p_memsz;
    }
    if (!found_pt_load)
        min_vaddr = 0;

    min_vaddr = PAGE_START(min_vaddr);
    max_vaddr = PAGE_END(max_vaddr);

    if (out_min_vaddr != NULL)
        *out_min_vaddr = min_vaddr;
    if (out_max_vaddr != NULL)
        *out_max_vaddr = max_vaddr;
    return max_vaddr - min_vaddr;
}

/* Return the address and size of the ELF file's .dynamic section in memory,
 * or null if missing.
 *
 * Input:
 *   phdr_table  -> program header table
 *   phdr_count  -> number of entries in tables
 *   load_bias   -> load bias
 * Output:
 *   dynamic       -> address of table in memory (null on failure).
 *   dynamic_flags -> protection flags for section (unset on failure)
 * Return:
 *   void
 */
static void phdr_table_get_dynamic_section(const ElfW(Phdr) *phdr_table, size_t phdr_count,
                                           ElfW(Addr) load_bias, ElfW(Dyn) **dynamic,
                                           ElfW(Word) *dynamic_flags)
{
    size_t i;

    *dynamic = NULL;
    for (i = 0; i < phdr_count; ++i) {
        const ElfW(Phdr) *phdr = &phdr_table[i];
        if (phdr->p_type == PT_DYNAMIC) {
            *dynamic = (ElfW(Dyn) *)(load_bias + phdr->p_vaddr);
            //MyLOGE("%s %p",__FUNCTION__,phdr->p_vaddr);
            if (dynamic_flags)
                *dynamic_flags = phdr->p_flags;
            return;
        }
    }
    return;
}
static void phdr_table_get_LOAD_section(ElfW(Phdr) *phdr_table, size_t phdr_count,
                                           ElfW(Addr) load_bias, ElfW(Phdr) ** loadsection,
                                           int *loadsection_count ,int Maxcount)
{
    size_t i;
    *loadsection_count = 0;
    int count = 0;
    for (i = 0; i < phdr_count; ++i) {
        ElfW(Phdr) *phdr = &phdr_table[i];
        if (phdr->p_type == PT_LOAD ) {
            if(Maxcount >= count)loadsection[count] = phdr;
            count ++;
        }
    }
    *loadsection_count = count;
    return;
}
static bool load_dynamic(struct yp_elf_module *m)
{
    ElfW(Dyn) *d;
    ElfW(Sword) Nameoff = 0;
    for (d = m->dynamic; d->d_tag != DT_NULL; ++d) {
        switch (d->d_tag) {
            case DT_SYMTAB:
                m->symtab = (ElfW(Sym) *)(m->load_bias + d->d_un.d_ptr);
                break;
            case DT_STRTAB:
                //LOGPOS;
                m->strtab = (char *)(m->load_bias + d->d_un.d_ptr);
                break;
            case DT_STRSZ:
                m->strtab_size = d->d_un.d_val;
                break;
            case DT_HASH:
                m->nbucket = ((uint32_t *)(m->load_bias + d->d_un.d_ptr))[0];
                m->nchain = ((uint32_t *)(m->load_bias + d->d_un.d_ptr))[1];
                m->bucket = (uint32_t *)(m->load_bias + d->d_un.d_ptr + 8);
                m->chain = (uint32_t *)(m->load_bias + d->d_un.d_ptr + 8 + m->nbucket *4);
                break;
            case DT_GNU_HASH:
                m->gnu_nbucket = ((uint32_t *)(m->load_bias + d->d_un.d_ptr))[0];
                // skip symndx
                m->gnu_maskwords = ((uint32_t *)(m->load_bias + d->d_un.d_ptr))[2];
                m->gnu_shift2 = ((uint32_t *)(m->load_bias + d->d_un.d_ptr))[3];

                m->gnu_bloom_filter = (ElfW(Addr) *)(m->load_bias + d->d_un.d_ptr + 16);
                m->gnu_bucket = (uint32_t *)(m->gnu_bloom_filter + m->gnu_maskwords);
                // amend chain for symndx = header[1]
                m->gnu_chain = m->gnu_bucket + m->gnu_nbucket -
                               ((uint32_t *)(m->load_bias + d->d_un.d_ptr))[1];

                if (!powerof2(m->gnu_maskwords)) {
                    //LOG_ERR("invalid maskwords for gnu_hash = 0x%x, in \"%s\" expecting power to two",
                    //        m->gnu_maskwords, m->name);
                    return false;
                }
                m->gnu_maskwords--;
                m->flags |= FLAG_GNU_HASH;
                break;
            case DT_SONAME:
                Nameoff = (d->d_un.d_val);
                break;

        }

    }

    if(Nameoff)m->soname = (char*)(&m->strtab[Nameoff]);

    if(!m->strtab)LOGPOS;
    return true;
}
static ElfW(Phdr) *find_loaded_phdr(struct yp_elf_module *m, ElfW(Phdr) *phdr_table,ElfW(Ehdr) * hdr)
{
    size_t i;
    ElfW(Addr) loaded_phdr = 0;
    const ElfW(Phdr) *pphdr;

    // If there is a PT_PHDR, use it directly.
    for (i = 0, pphdr = phdr_table; i < hdr->e_phnum; ++i, ++pphdr) {
        if (pphdr->p_type == PT_PHDR) {
            loaded_phdr = (ElfW(Addr))(m->load_bias + pphdr->p_vaddr);
            break;
        }
    }

    // Otherwise, check the first loadable segment. If its file offset
    // is 0, it starts with the ELF header, and we can trivially find the
    // loaded program header from it.
    if (loaded_phdr == 0) {
        for (i = 0, pphdr = phdr_table; i < hdr->e_phnum; ++i, ++pphdr) {
            if (pphdr->p_type == PT_LOAD) {
                if (pphdr->p_offset == 0) {
                    const ElfW(Ehdr) *ehdr = (const ElfW(Ehdr) *)(m->load_bias + pphdr->p_vaddr);
                    loaded_phdr = (ElfW(Addr))((char *)ehdr + ehdr->e_phoff);
                    break;
                }
                break;
            }
        }
    }

    if (loaded_phdr == 0) {
        //LOG_ERR("can't find loaded phdr for \"%s\"", m->name);
        return NULL;
    }

    // Ensures that our program header is actually within a loadable
    // segment. This should help catch badly-formed ELF files that
    // would cause the linker to crash later when trying to access it.
    for (i = 0, pphdr = phdr_table; i < hdr->e_phnum; ++i, ++pphdr) {
        ElfW(Addr) seg_start, seg_end;

        if (pphdr->p_type != PT_LOAD)
            continue;
        seg_start = m->load_bias + pphdr->p_vaddr;
        seg_end = seg_start + pphdr->p_filesz;
        if (seg_start <= loaded_phdr
            && (loaded_phdr + hdr->e_phnum * sizeof(ElfW(Phdr)) <= seg_end)) {
            //LOG_DEBUG("find loaded phdr for \"%s\" done", m->name);
            return (ElfW(Phdr) *)loaded_phdr;
        }
    }

    //LOG_ERR("\"%s\" loaded phdr 0x%llx not in loadable segment", m->name, loaded_phdr);
    return NULL;
}
yp_elf_module* initMYelf_module(yp_elf_module * m,ElfW(Ehdr) * hdr)
{
    if(!m) return 0;
    ElfW(Addr) min_vaddr;

    ElfW(Phdr) *phdr_table = (ElfW(Phdr) *)((char *)hdr + hdr->e_phoff);
    m->size = phdr_table_get_load_size(phdr_table, hdr->e_phnum, &min_vaddr, NULL);
    m->base = (ElfW(Addr))hdr;
    m->load_bias = (char *)hdr - (char *)min_vaddr;
    m->phdr = find_loaded_phdr(m, phdr_table,hdr);
    if(!m->phdr)  return 0;
    m->phnum = hdr->e_phnum;
    phdr_table_get_dynamic_section(m->phdr, m->phnum, m->load_bias, &m->dynamic, NULL);
    phdr_table_get_LOAD_section(m->phdr, m->phnum, m->load_bias, m->loadsection, &m->load_count,m->MaxLOAD_count);
    while(m->load_count > m->MaxLOAD_count)
    {
        m->MaxLOAD_count = m->MaxLOAD_count*2;
        if(m->loadsection) free(m->loadsection);
        m->loadsection = (ElfW(Phdr)**)malloc(sizeof(ElfW(Phdr)*)*(m->MaxLOAD_count));
        memset(m->loadsection,0, sizeof(ElfW(Phdr)*)*(m->MaxLOAD_count));
        phdr_table_get_LOAD_section(m->phdr, m->phnum, m->load_bias, m->loadsection, &m->load_count,m->MaxLOAD_count);
    }
    if(!m->dynamic) return 0;
    m->soname = 0;
    load_dynamic(m);
    return m;
}
void* yp_dlsym(yp_elf_module* m,char* func_name)
{
    if(!m)
        return 0;
    ElfW(Sym *) s = lookup_symbol_in_module(m,func_name);
    if(!s)
    {
        return 0;
    }

    void * ret = (void *)(m->load_bias + s->st_value);
    //__android_log_print(ANDROID_LOG_ERROR,"@@@", "%s : %s value  0x%08x \n",__FUNCTION__,func_name,ret);
    return ret;
}
yp_elf_module*  yp_dlopen(char *SOname)
{
    yp_elf_module * handle = (yp_elf_module *)malloc(sizeof(yp_elf_module));
    memset(handle,0, sizeof(yp_elf_module));
    handle->MaxLOAD_count = 10;
    handle->loadsection = (ElfW(Phdr)**)malloc(sizeof(ElfW(Phdr)*)*handle->MaxLOAD_count);
    memset(handle->loadsection,0, sizeof(ElfW(Phdr)*)*handle->MaxLOAD_count);
    MemInfo MemorInfo(getpid());
    std::vector<MapsStruct>  map_v;
    MemorInfo.ImageMeminfo(SOname,map_v);
    int i = 0;
    for( i = 0;i<map_v.size();i++)
    {
        if(map_v[i].perms_r == 'r' && map_v[i].perms_x == 'x' && map_v[i].perms_sp == 'p')
        {
            ElfW(Ehdr) *hdr = (ElfW(Ehdr)*)(map_v[i].start_add);
            if (!memcmp(hdr->e_ident, ELFMAG, SELFMAG))//校验elf头
            {
//                if(handle->image_path)free(handle->image_path);
//                handle->image_path = (char*)malloc( map_v[i].image_path.length() +10);
//                memset(handle->image_path,0,map_v[i].image_path.length() +10);
//                strcpy(handle->image_path,map_v[i].image_path.c_str());
                ///__android_log_print(ANDROID_LOG_ERROR,"@@@", "%s: Base 0x%08x \n", SOname,(char*)hdr);
                break;
            }
        }

    }
    if( map_v.size() > 0 && i != map_v.size() && initMYelf_module(handle,(ElfW(Ehdr)*)(map_v[i].start_add)))
    {
        return handle;
    } else
    {
        map_v.clear();
        MemorInfo.permsInfo("r-xp",map_v);
        for( i = 0;i<map_v.size();i++)
        {
            ElfW(Ehdr) *hdr = (ElfW(Ehdr)*)(map_v[i].start_add);
            if (!memcmp(hdr->e_ident, ELFMAG, SELFMAG))//校验elf头
            {
                initMYelf_module(handle,(ElfW(Ehdr)*)(map_v[i].start_add));
                //__android_log_print(ANDROID_LOG_ERROR,"@@@x", "%s\n", handle->soname);
                if(handle->soname &&strstr(handle->soname,SOname)!= 0)
                {
//                    if(handle->image_path)free(handle->image_path);
//                    handle->image_path = (char*)malloc( map_v[i].image_path.length() +10);
//                    memset(handle->image_path,0,map_v[i].image_path.length() +10);
//                    strcpy(handle->image_path,map_v[i].image_path.c_str());
                    return handle;
                }
                //__android_log_print(ANDROID_LOG_ERROR,"@@@", "%s: Base 0x%08x \n", SOname,(char*)hdr);

            }
        }
        if(handle)free(handle);
        return NULL;
    }
    if(handle)free(handle);
    return NULL;
}
void yp_dlclose(yp_elf_module * handle)
{

    if(handle->loadsection) free(handle->loadsection);
    handle->loadsection = 0;
    if(handle)free(handle);
}
void writeFile(char* Startadd ,u_long size, char *path)
{
    if(Startadd == 0)
    {
        //LOGPOS;
        return;
    }
    FILE* FP = fopen(path,"wb+");
    if(FP)
    {
        fwrite((char*)Startadd,0x1,size/0x1,FP);
        fclose(FP);
    } else
    {
        //LOGPOS;
    }
    return;
}
int copyfile(char * des_file,char * src_file) {
    FILE * fp2 = fopen(src_file, "rb");
    if(!fp2) return -1;
    int size =0;
    struct stat st;
    if(stat(src_file,&st)==0)
        size = st.st_size;
    else
        return -1;
    char *buffer = (char *)malloc(size+2);
    int readed = fread(buffer, 1,size , fp2);
    fclose(fp2);
    writeFile(buffer,size,des_file);
    free(buffer);
    return 0;
}
void yp_dumpElf(yp_elf_module * handle, char * FixFileName,char * srcfile,std::vector<u_long> section)
{
    FILE* fd = 0;
    if(copyfile(FixFileName,srcfile)==0)
    {
        fd = fopen(FixFileName, "rb+");
        for(int i =0;i<handle->load_count;i++)//
        {
            //MyLOGE("%s %p %p",__FUNCTION__,handle->loadsection[i]->p_vaddr,handle->loadsection[i]->p_filesz);
            //if(i != 1)
            {

                //if((handle->loadsection[i]->p_align&PF_W) != PF_W)
                for (int j =0; j<(section.size()/2);j++)
                {
                    u_long Start_add = section[j*2];
                    u_long End_add = section[j*2+1];
                    mprotect((void *)((u_long)(handle->loadsection[i]->p_vaddr + handle->load_bias)),  handle->loadsection[i]->p_filesz, PROT_READ | PROT_WRITE|PROT_EXEC);
                    if(Start_add >= (u_long)(handle->loadsection[i]->p_vaddr) && (End_add - Start_add) < handle->loadsection[i]->p_filesz)
                    {
                        fseek(fd,handle->loadsection[i]->p_offset + (Start_add - (u_long)(handle->loadsection[i]->p_vaddr)),SEEK_SET);
                        fwrite((char*)(Start_add + handle->load_bias),0x1,(End_add - Start_add)/0x1,fd);
                        fflush(fd);
                    }

                }
            }

        }
        fclose(fd);
    }
    return;
}