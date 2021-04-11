//
// Created by Administrator on 2017/11/29.
//
#include <malloc.h>
#include <pthread.h>
#include <string>
#include <unistd.h>
#include <string.h>
#include <fcntl.h>
#include <stdlib.h>
#include "memInfo.h"

MemInfo::~MemInfo()
{
    clearMemmap();
    return;
}
MemInfo::MemInfo(pid_t Pid)
{
    char mapspath[255] = {};
    sprintf(mapspath,"/proc/%d/maps", Pid);
    pid = Pid;
    ReadProcessMaps(mapspath);
    return ;
}
int MemInfo::ImageMeminfo(char *image,std::vector<MapsStruct> & map_v)
{
    std::string tm_str = "/";
    tm_str = tm_str+image;
    for(int i =0; i<m_memmap.size();i++)
    {
        if(strstr(m_memmap[i].image_path.c_str(),tm_str.c_str()) != 0)
        {
            map_v.push_back(m_memmap[i]);
        }
    }
    return 1;
}
std::vector<MapsStruct> * MemInfo::allMeminfo()
{
    return &m_memmap;
}
int MemInfo::permsInfo(char perms[4],std::vector<MapsStruct> & map_v)
{
    for(int i =0; i<m_memmap.size();i++)
    {
        if(
                (perms[0] == '-'||m_memmap[i].perms_r==perms[0])
                &&(perms[1] == '-' || m_memmap[i].perms_w==perms[1])
                &&(perms[2] == '-' || m_memmap[i].perms_x==perms[2])
                &&(perms[3] == '-' || m_memmap[i].perms_sp==perms[3])
                )
        {
            map_v.push_back(m_memmap[i]);
        }
    }
    return 1;
}
int MemInfo::getline_(int file, std::string &tempLinexx, uint64_t &point) {

    tempLinexx = "";
    int nIdx = 0;

#define MAX_LINE_SIZE 1024
    char szNewBuff[MAX_LINE_SIZE] = {0};

    while (true) {
        off64_t seekret = lseek64(file, (uint64_t) point, SEEK_SET);
        if (seekret < 0) {
            break;
        }

        int readed = read(file, &szNewBuff[nIdx], sizeof(char));
        point += readed;

        if (readed != sizeof(char) || szNewBuff[nIdx] == '\n') {
            szNewBuff[nIdx] == 0;
            tempLinexx = szNewBuff;
            break;
        }

        nIdx += readed;
        if (nIdx >= MAX_LINE_SIZE) {
            break;
        }
    }

    return tempLinexx.size() > 0;
}
int MemInfo::clearMemmap()
{
    for(int i = 0; i<m_memmap.size();i++)
    {
        m_memmap[i].image_path.clear();
    }
    m_memmap.clear();
    return 1;
}
int MemInfo::ReadProcessMaps(char * mapspath)
{
    MapsStruct map_i;
    int fp = 0;
    std::string tempLine = "";
    //memset(&map_i,0, sizeof(MapsStruct));
    fp = open(mapspath , O_RDONLY);
    if(!fp)
    {
        LOGPOS;
        return 0;
    }
    uint64_t point =0;
    char *temp = 0;
    char *tempx = 0;
    int i =0 ;
    clearMemmap();
    while(getline_(fp,tempLine,point))
    {
        i++;
        temp = (char *)tempLine.c_str();
        map_i.start_add = strtoull(temp,&temp,0x10);
        map_i.end_add = strtoull(temp+1,&temp,0x10);
        map_i.perms_r = temp[1];
        map_i.perms_w = temp[2];
        map_i.perms_x = temp[3];
        map_i.perms_sp = temp[4];
        map_i.offset_file = strtoul(&temp[6],&temp,0x10);
        tempx = strstr(&temp[1],":");
        memcpy(map_i.maindev,&temp[1], (unsigned long long)tempx - (unsigned long long)(&temp[1]));
        temp = tempx;
        tempx = strstr(&temp[1]," ");
        memcpy(map_i.assidev,&temp[1], (unsigned long long)tempx - (unsigned long long)(&temp[1]));
        temp = tempx;
        map_i.inode = strtoull(&temp[1],&temp,0x10);
        while(*temp == 0x20) temp++;
        map_i.image_path = strdup(temp);
        m_memmap.push_back(map_i);
    }
    close(fp);
    if(m_memmap.size()<=1)
    {
        LOGPOS;
    }
    return 1;

}
