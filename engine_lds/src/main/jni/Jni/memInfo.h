//
// Created by Administrator on 2017/11/29.
//

#ifndef XXTEST_MEMINFO_H
#define XXTEST_MEMINFO_H

#include <vector>
#include <android/log.h>
#include <string>

//#define  LOG_TAG "INJECT"
//#define  LOGD(fmt, args...)  __android_log_print(ANDROID_LOG_DEBUG,LOG_TAG, fmt, ##args)
//#define logPos  LOGD("@@@: %s:%d\r\n", __FUNCTION__,__LINE__)
typedef struct {
    unsigned long long start_add;
    unsigned long long end_add;
    char perms_r;
    char perms_w;
    char perms_x;
    char perms_sp;
    unsigned long offset_file;
    char maindev[10];
    char assidev[10];
    unsigned long inode; ///映像文件的节点号
    std::string image_path;
} MapsStruct, *PMapsStruct;
class MemInfo
{
public:
    ~MemInfo();
    MemInfo(pid_t Pid);
    pid_t pid;
    int ImageMeminfo(char *image , std::vector<MapsStruct> & map_v);
    int permsInfo(char perms[4],std::vector<MapsStruct> & map_v);
    std::vector<MapsStruct> * allMeminfo();
private:
    std::vector<MapsStruct>  m_memmap;
    //pthread_mutex_t memorymutex;

    int getline_(int file, std::string &tempLine,uint64_t &point);
    int ReadProcessMaps(char * mapspath);
    int clearMemmap();

};

#define MYLOG_TAG "@@@x"
#define LOGPOS __android_log_print(ANDROID_LOG_ERROR,MYLOG_TAG, "%s::%d\n", __FUNCTION__,__LINE__)
#endif //XXTEST_MEMINFO_H
