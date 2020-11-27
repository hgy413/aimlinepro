
#ifndef EBALLAIMASSIST_EBALLHELPER_H
#define EBALLAIMASSIST_EBALLHELPER_H

#include <set>
#include "yp_dlfunc.h"

#define OPENVIP
#if defined(__LP64__)
#define  isValidPtr(ptr)  \
    ((((u_long)(ptr) > 0xffff )&& ((u_long)(ptr) < 0xffffffff00000000) )? 1 : 0)
#else
#define  isValidPtr(ptr)  \
    ((((((u_long)(ptr) > 0xffff) && (u_long)(ptr) < 0xffff0000) ) )? 1 : 0)
#endif

#define safe_readex(type, resout, point, offset)\
    resout = 0;\
    if( isValidPtr(point) )\
    {\
        resout =  *(type *)(point+offset);\
    }\
    else\
    {\
        /*LOGPOS;*/\
    }
#define safe_read(type, resout, point, offset)\
    type resout = 0;\
    if( isValidPtr(point) )\
    {\
        resout =  *(type *)(point+offset);\
    }\
    else\
    {\
        /*LOGPOS;*/\
    }

class EBallHelper {
public:
    int BallSize = 0xA8;
    double ball_Radius = 0.0l;
    u_long GameManager_add_offs = 0;
    u_long mVisualCue_off   = 0;
    u_long visualGuide_off  = 0;
    u_long CueBall_mov_line_off = 0;
    u_long BallALinePos_off = 0;
    u_long BallBLinePos_off = 0;
    u_long isNoMoving_off = 0;
    u_long aimAngle_off = 0;
    u_long visualGuide_Table_off = 0;
    u_long Table_visualTableOrigin_off = 0;
    u_long Table_tableBounds_off = 0;
    u_long Table_Balls_off = 0;
    u_long key_off = 0;
    u_long proportion_off = 0;

    u_long GL_width_off  = 0;
    u_long GL_height_off = 0;

    u_long virtureCueBall_off =  0;
    u_long isKindOfClass_off = 0;
    u_long Ball_position_off  = 0;
    u_long Ball_Velocity_off  = 0;
    u_long Ball_State  = 0;
    u_long getCueBall_func_off  = 0;
    u_long findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0;
    u_long Collision_time_off = 0;
    u_long CUE_PROPERTIES_ACCURACY_data_off = 0;
    u_long CUE_Fource_data_off = 0;
    u_long BallBallCollision_ballB_off = 0;
    u_long visualGuide_currtype_off = 0;
    u_long Ball_Type = 0;


    u_long Get_Global_Class_func_off = 0;
    u_long indexOfObject_func_off = 0;
    u_long count_func_off = 0;
    u_long objectAtIndex_func_off = 0;

    u_long get_class_Func_off = 0;
    u_long class_str_data_off = 0;
    u_long isKindOfClass_str_data_off = 0;

    u_long GameRuning_off = 0;

    u_long (*Get_Global_Class_func)( char *);
    u_long (*get_class_Func)( u_long, u_long);
    bool inited = false;
    yp_elf_module * handleandroid = 0;
    int size_data = 0;
    char * tmpdata = 0;
    u_long virtureCueBall = 0;
    int virtureCueBall_size = 0;
    jclass NativeHelperClass;
    jmethodID g_showMessageBox_Mid = 0;
    jmethodID g_showMessageBox_Mid_old = 0;
    jmethodID g_getAPKSigningSignature_Mid_old = 0;
    jmethodID g_deviceID_Mid = 0;
    jmethodID g_deviceID_Mid_old = 0;
    jmethodID g_isAppInstalled_Mid = 0;
    jmethodID g_getAbsolutePath_Mid = 0;
    jmethodID g_pathForSaveFile_Mid = 0;
    jmethodID g_isDeviceRooted_Mid_old = 0;
    std::set<jmethodID> g_isAppInstalled_Mid_old;
    jmethodID g_enableCrashReporting = 0;

    char * (*getResourcePath)();

    ~EBallHelper();
    EBallHelper();
    void  init_dataBase();
    void  GL_Positon_2_Screen_Position(float * Screen_x,float * Screen_y, float Gl_X , float Gl_Y,float Screen_width,float Screen_height);
    void  get_move_speed_x_y(double *Velocity, double *a2, double *angle);
    void  Updata_vel_1910990(double* BallA_position, double* BallB_position,double* BallA_Velocity, double* BallB_Velocity);
    bool  My_isKindOfClass(u_long class1);
    u_long  my_Get_Time_B2Ball(double *time, u_long BallA, u_long BallB);
    u_long  MY_findFirstCollisionBall_timeSliceFraction_playSound_func(u_long table_1, u_long a2, u_long movingBall, double *lasttime);
    void  MY_get_BallA_BallB_line(u_long visualGuide,double * BallA,double * BallB);
    void  Get_BallA_BallB(float * BallALinePosition,float * BallBLinePosition,float * BallBRebound_Position,float width ,float height);
    void  Table_Positon_2_GL_Position(float * GL_x,float * GL_y, double Table_X , double Table_Y,float Origin_x,float Origin_y);
    void  Get_Rebound_line(float * Get_Rebound_line,float width ,float height);
    static void *  worker_V_16_176(void*);
};
//__attribute__ ((visibility ("default"))) void on_dlopen(const char *name, void *handle);
//__attribute__ ((visibility ("default"))) int plugin_init(CPluginParam *p);
//__attribute__ ((visibility ("default"))) char* plugin_invoke(const char *jsonParam);


#endif// EBALLAIMASSIST_EBALLHELPER_H