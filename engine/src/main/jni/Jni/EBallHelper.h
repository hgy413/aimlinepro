
#ifndef EBALLAIMASSIST_EBALLHELPER_H
#define EBALLAIMASSIST_EBALLHELPER_H

#include "yp_dlfunc.h"

class EBallHelper {
public:
    ~EBallHelper();
    EBallHelper();

    void init_dataBase();
    static void *  workerThread(void*);


public:
    yp_elf_module * handleandroid = 0;
    bool inited = false;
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

    int size_data = 0;
    char * tmpdata = 0;
    u_long virtureCueBall = 0;
    int virtureCueBall_size = 0;
};

#endif// EBALLAIMASSIST_EBALLHELPER_H