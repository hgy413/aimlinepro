//
// Created by WYP on 2019/3/27.
//

#ifndef ELFLOADER_TEST_YP_DLFUNC_H
#define ELFLOADER_TEST_YP_DLFUNC_H
#include <elf.h>
#include <stdio.h>
#include <stdlib.h>
#include <stdint.h>
#include <stdbool.h>
#include "memInfo.h"
#include <vector>
#include <string.h>
#include <jni.h>
#include <unistd.h>

#if defined(__LP64__)
#define ElfW(what) Elf64_ ## what
#define ELFW(what) ELF64_ ## what
#else
#define ElfW(what) Elf32_ ## what
#define ELFW(what) ELF32_ ## what
#endif
#define FLAG_LINKED     0x00000001
#define FLAG_GNU_HASH   0x00000002

#define powerof2(x) ((((x)-1)&(x))==0)

#define PAGE_START(x) ((x) & PAGE_MASK)
#define PAGE_OFFSET(x) ((x) & ~PAGE_MASK)
#define PAGE_END(x) PAGE_START((x) + (PAGE_SIZE-1))

struct yp_elf_module {
    uint32_t flags;


    ElfW(Addr) base;
    size_t size; 
    ElfW(Addr) load_bias;

    ElfW(Phdr) *phdr; 
    size_t phnum;
    ElfW(Dyn) *dynamic;
    ElfW(Phdr) ** loadsection;
    int MaxLOAD_count;
    int load_count;
    const char *strtab;
    size_t strtab_size;
    ElfW(Sym) *symtab;

    /* ELF hash*/
    size_t nbucket;
    size_t nchain;
    uint32_t *bucket;
    uint32_t *chain;
    /* GUN Hash */
    size_t gnu_nbucket;
    uint32_t *gnu_bucket;
    uint32_t *gnu_chain;
    uint32_t gnu_maskwords;
    uint32_t gnu_shift2;
    ElfW(Addr) *gnu_bloom_filter;
    char *soname;
    //char * image_path;
};
#define MYLOG_TAG "@@@x"
#define LOGPOS  //__android_log_print(ANDROID_LOG_ERROR,MYLOG_TAG, "%s::%d\n", __FUNCTION__,__LINE__)
#define MyLOGE(...) //__android_log_print(ANDROID_LOG_ERROR, MYLOG_TAG, __VA_ARGS__)
/* 返回值  true (成功) false (失败)
 *
 * 输入:
 *   handle  -> malloc(sizeof)
 *   SOname
 * Output:
 *   dynamic       -> address of table in memory (null on failure).
 *   dynamic_flags -> protection flags for section (unset on failure)
 * Return:
 *   void
 */
yp_elf_module* yp_dlopen(char *SOname);

void* yp_dlsym(yp_elf_module* m,char* func_name);

void yp_dlclose(yp_elf_module * handle);

/**
 *
 * @param handle
 * @param FixFileName
 * @param srcfile
 * @param section
   std::vector<u_long> section;

    section.push_back(0x86DB40);
    section.push_back(0x88C1C0);//.rodata

    section.push_back(0x8B9000);
    section.push_back(0xC97568); //.data

    yp_dumpElf(handleandroid,"/data/data/com.supercell.clashofclans/dumpx_libg.so","/data/data/com.supercell.clashofclans/lib/libg.so",section);
 */
void yp_dumpElf(yp_elf_module * handle, char * FixFileName,char * srcfile,std::vector<u_long> section);

#endif //ELFLOADER_TEST_YP_DLFUNC_H
