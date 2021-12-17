//
// Created by WYP on 2019/8/5.
//

#include <sys/mman.h>
#include <pthread.h>
#include "EBallHelper.h"
#include "cJSON.h"
#include <math.h>
#include <sys/stat.h>
#include <dlfcn.h>
#include <syscall.h>
#include <dirent.h>
#include <sys/socket.h>
#include <unwind.h>
#include <core/log.h>

#if defined(__LP64__)
    #define Gl_type double
#else
    #define Gl_type float
#endif

#define HOOK_ADD(add, func) MSHookFunction((void *) (add), (void *) new_##func,(void **) &orig_##func);

EBallHelper::~EBallHelper()
{
    if(tmpdata) free(tmpdata);
    if(virtureCueBall) free((void*)virtureCueBall);
    virtureCueBall = 0;
    size_data = 0;
    return;
}

EBallHelper::EBallHelper()
{
    size_data = 700;
    tmpdata = (char*)malloc(size_data);
    virtureCueBall_size = (BallSize+(5* sizeof(u_long)));
    virtureCueBall = (u_long)malloc(virtureCueBall_size);
    memset((void*)virtureCueBall,0,virtureCueBall_size);

    pthread_t th[10];
    pthread_create(&th[0], 0, worker_V_16_176, (void *) this);

    return ;
}

void  EBallHelper::GL_Positon_2_Screen_Position(float * Screen_x,float * Screen_y, float Gl_X , float Gl_Y,float Screen_width,float Screen_height)
{
    if(!handleandroid || inited == false)
        return;
    if(!*(int*)(handleandroid->base + GameRuning_off))
        return;
    safe_read(Gl_type,GL_width,handleandroid->base,GL_width_off);
    safe_read(Gl_type,GL_height,handleandroid->base,GL_height_off);
    //float GL_width = *(Gl_type *)(handleandroid->base + GL_width_off);
    //float GL_height = *(Gl_type*)(handleandroid->base + GL_height_off);
    *Screen_x = Gl_X / GL_width * Screen_width;
    *Screen_y = Screen_height - (Gl_Y / GL_height * Screen_height);
    return;
}

void  EBallHelper::get_move_speed_x_y(double *Velocity, double *a2, double *angle)
{
    double *angle_1; // r4
    double *v4; // r5
    double *v5; // r6
    double sin_a; // d8
    double cos_a; // r0
    double v8; // d1
    double v9; // d0

    angle_1 = angle;
    v4 = a2;
    v5 = Velocity;
    sin_a = sin(*angle);
    cos_a = cos(*angle_1);
    v8 = v4[1];
    v9 = sin_a * *v4 + cos_a * v8;                // 基础速度
    v5[0] = cos_a * *v4 - sin_a * v8;
    v5[1] = v9;
}
void  EBallHelper::Updata_vel_1910990(double* BallA_position, double* BallB_position,double* BallA_Velocity, double* BallB_Velocity)
{
    double v4; // d12
    double v5; // d13
    double v6; // d8
    double v7; // d9
    double v8; // d10
    double v9; // d11
    double v10; // d0
    double v11; // d1
    double v12; // d0
    double v13; // d2
    double v14; // d3
    double v15; // d4
    double v16; // d2
    double v17; // d0
    double v18; // d1
    v4 = BallA_position[0] - BallB_position[0];
    v5 = BallA_position[1] - BallB_position[1];
    v6 = BallB_Velocity[0];
    v7 = BallB_Velocity[1];
    v8 = BallA_Velocity[0];
    v9 = BallA_Velocity[1];
    v10 = 1.0l / sqrt(v4 * v4 + v5 * v5);// 1.0l
    v11 = v5 * v10;
    v12 = v4 * v10;
    v13 = -(v12 * v8) - v9 * v11;
    v14 = v6 * v12 + v7 * v11;
    v15 = -(v12 * v13);
    v16 = -(v11 * v13);
    v17 = v12 * v14;
    v18 = v11 * v14;
    BallA_Velocity[0] = v17 - (v15 - v8);
    BallA_Velocity[1] = v18 - (v16 - v9);
    BallB_Velocity[0] = v15 - (v17 - v6);
    BallB_Velocity[1] = v16 - (v18 - v7);
    return;
}

bool  EBallHelper::My_isKindOfClass(u_long class1)
{
    u_long ( *class_Func)(u_long , u_long);
    bool ( *isKindOfClass_func_XX)(u_long, u_long, u_long);
    u_long BallBallCollision = Get_Global_Class_func("BallBallCollision");
    //LOGPOS;
    if(!isValidPtr(BallBallCollision))return 0;
    //LOGPOS;
    *(u_long*)(&class_Func) = get_class_Func(BallBallCollision,(u_long)(handleandroid->base + class_str_data_off));
    //LOGPOS;
    if(!isValidPtr(class_Func))return 0;
    //LOGPOS;
    *(u_long*)(&isKindOfClass_func_XX) = get_class_Func(class1,(u_long)(handleandroid->base + isKindOfClass_str_data_off));
    //LOGPOS;
    if(!isValidPtr(isKindOfClass_func_XX))return 0;
    //LOGPOS;
    u_long class_base = class_Func(BallBallCollision,(u_long)(handleandroid->base + class_str_data_off));
    //LOGPOS;
    if(!class_base)return 0;
    return isKindOfClass_func_XX(class1,(u_long)(handleandroid->base + isKindOfClass_str_data_off),class_base);
}
u_long  EBallHelper::my_Get_Time_B2Ball(double *time, u_long BallA, u_long BallB)
{
    double *out_time = time;
    if(!isValidPtr(BallA))
        return 0;
    if(!isValidPtr(BallB))
        return 0;
    double * BallA_position =((double*)(BallA+Ball_position_off));
    double * BallB_position =((double*)(BallB+Ball_position_off));
    double * BallA_Velocity =((double*)(BallA+Ball_Velocity_off));
    double * BallB_Velocity =((double*)(BallB+Ball_Velocity_off));
    double Xdist = BallB_position[1] - BallA_position[1];
    double x_pow = BallB_Velocity[1] - BallA_Velocity[1];// Y加速度
    double Ydist = BallB_position[0] - BallA_position[0];
    double y_pow = BallB_Velocity[0] - BallA_Velocity[0];// X加速度
    double v10 = 2.0 * (Ydist * y_pow + Xdist * x_pow);
    double spacing= 0.0;
    double heli; // d8
    double v13; // d0
    double time_1; // d0
    if ( v10 >= 0.0
         || (spacing = ball_Radius                 // 间距
                       + ball_Radius,
             heli = y_pow * y_pow + x_pow * x_pow,
             v13 = (Ydist * Ydist + Xdist * Xdist - spacing * spacing) * (heli * 4.0),
            v10 * v10 < v13)
         || (time_1 = (-v10 - sqrt(v10 * v10 - v13)) / (heli * 2.0), time_1 < 0.0)
            )
    {
        return 0;
    }
    *out_time = time_1;
    return 1;
}
u_long  EBallHelper::MY_findFirstCollisionBall_timeSliceFraction_playSound_func(u_long table_1, u_long a2, u_long movingBall, double *lasttime)
{
    u_long (*indexOfObject)(u_long, u_long , u_long);
    u_long (*count_func)(u_long, u_long name);
    u_long (*objectAtIndex)(u_long, u_long name, u_long);
    *(u_long*)(&indexOfObject) = (u_long)(handleandroid->base + indexOfObject_func_off);
    *(u_long*)(&count_func) = (u_long)(handleandroid->base + count_func_off);
    *(u_long*)(&objectAtIndex) = (u_long)(handleandroid->base + objectAtIndex_func_off);
    safe_read(u_long,Balls,table_1,Table_Balls_off);
    safe_read(int,BallState,movingBall,Ball_State);
    safe_read(int,BallType,movingBall,Ball_Type);
    double time = 0.0;
    *lasttime = 5000000000000;
    u_long Ret_ball = 0;
    if(BallState == 1)
    {
        if(!isValidPtr(Balls))
            return 0;
        //u_long movingBall_index = indexOfObject(Balls,0,movingBall);
        if(!isValidPtr(Balls))
            return 0;
        u_long count = count_func(Balls,0);
        //u_long i = movingBall_index + 1;
        u_long i = 0;
        if ( BallType == 8 )
        {
            i = 1;
        } else
        {
            return 0;
        }
        for(i;i<count;i++)
        {
            if(!isValidPtr(Balls))
                return 0;
            u_long Ball_object = objectAtIndex(Balls,0,i);
            if(!isValidPtr(Ball_object))
                return 0;
            safe_read(int,tmp_BallState,Ball_object,Ball_State);
            if(tmp_BallState == 1)
            {
                u_long retxxfa = my_Get_Time_B2Ball(&time,movingBall,Ball_object);
                if ( retxxfa )
                {
                    if(time<*lasttime)
                    {
                        Ret_ball = Ball_object;
                        *lasttime = time;
                    }

                }
            }
        }
    } else
    {
        return 0;
    }
    return  Ret_ball;
}

void  EBallHelper::MY_get_BallA_BallB_line(u_long visualGuide_add,double * BallBase,double * BallH,double * BallA,double * BallB)
{
    u_long (*getCueBall_func)(u_long);
    u_long (*findFirstCollisionBall_timeSliceFraction_playSound_func)(u_long table_1, u_long a2, u_long movingBall, double *a4, u_long a5);
    double CUE_PROPERTIES_ACCURACY = *(double*)(handleandroid->base + CUE_PROPERTIES_ACCURACY_data_off);
    *(u_long*)(&getCueBall_func) = (u_long)(handleandroid->base + getCueBall_func_off);
    *(u_long*)(&findFirstCollisionBall_timeSliceFraction_playSound_func) = (u_long)(handleandroid->base + findFirstCollisionBall_timeSliceFraction_playSound_func_off);
    //u_long Table = *(u_long*)(visualGuide_add + visualGuide_Table_off);
    safe_read(u_long,Table,visualGuide_add,visualGuide_Table_off)
    if(!isValidPtr(Table))
        return;
    //LOGPOS;
    u_long CueBall = getCueBall_func(Table);
    //LOGPOS;
    safe_read(u_long,virtureCueBall_xx,visualGuide_add,virtureCueBall_off)
    //u_long virtureCueBall = *(u_long*)(visualGuide_add + virtureCueBall_off);
    if(!isValidPtr(virtureCueBall_xx))
        return;
    if(!isValidPtr(virtureCueBall))
        return;
    memset((void*)virtureCueBall,0,virtureCueBall_size);
    memcpy((void*)virtureCueBall,(const void*)virtureCueBall_xx,virtureCueBall_size);
    double* CueBall_position = (double*)(CueBall + Ball_position_off);
    ((double*)(virtureCueBall+Ball_position_off))[0] = CueBall_position[0];
    ((double*)(virtureCueBall+Ball_position_off))[1] = CueBall_position[1];
    double fource[2] = {1.0l,0.0l};
    double Moving_Velocity[2] = {0.0l,0.0l};
    get_move_speed_x_y(Moving_Velocity,fource, (double *)(visualGuide_add + aimAngle_off));
    ((double*)(virtureCueBall+Ball_Velocity_off))[0] = Moving_Velocity[0];
    ((double*)(virtureCueBall+Ball_Velocity_off))[1] = Moving_Velocity[1];

    double nothing[5]= {0.0f};
    safe_readex(double,nothing[0],handleandroid->base,CUE_Fource_data_off)
    //nothing[0] = *(double *)(handleandroid->base+ CUE_Fource_data_off);
    safe_readex(double,nothing[1],handleandroid->base,CUE_Fource_data_off+8)
    //nothing[1] = *(double *)(handleandroid->base+ CUE_Fource_data_off+8);
    u_long ballB = 0;
    double Moving_time =0;
    if(indexOfObject_func_off == 0)
    {
//        u_long Collision = findFirstCollisionBall_timeSliceFraction_playSound_func(Table,0,virtureCueBall,nothing,0);
//        if(!isValidPtr(Collision))
//            return;
//        bool isKindOfClass = My_isKindOfClass(Collision);
//        if(!isKindOfClass)
//        {
//            //LOGPOS;
//            return;
//        }
//        safe_readex(u_long,ballB,Collision,BallBallCollision_ballB_off)
//        safe_readex(double,Moving_time,Collision,Collision_time_off);
    } else
    {
        //LOGPOS;
        Moving_time = 0;
        ballB = MY_findFirstCollisionBall_timeSliceFraction_playSound_func(Table,0,virtureCueBall,&Moving_time);
    }

    //u_long ballB = *(u_long*)(Collision +BallBallCollision_ballB_off);

    if(!isValidPtr(ballB))
        return;
    safe_read(int,MyballType,visualGuide_add,visualGuide_currtype_off)
    //int MyballType = *(int*)(visualGuide_add + visualGuide_currtype_off);
    if(MyballType == 8)
    {
        //LOGPOS;
        return;
    }
    safe_read(int,BballType,ballB,Ball_Type)
    //int BballType = *(int*)(ballB + Ball_Type);
    //MyLOGE("%s::MyballType %p BballType %p",__FUNCTION__,MyballType,BballType);

    if(MyballType != -1 && BballType != MyballType)
        return;
    //double Moving_time = *(double*)(Collision + Collision_time_off);
    ////////////
    double x_distance = ((double*)(virtureCueBall+Ball_Velocity_off))[0] * Moving_time;
    double y_distance = ((double*)(virtureCueBall+Ball_Velocity_off))[1] * Moving_time;
    //MyLOGE("%s x_distance %lf y_distance%lf",__FUNCTION__,x_distance,y_distance);
    double line_percent = 1.0l / sqrt(x_distance * x_distance + y_distance * y_distance);
    double BallBase_position[2] = {CueBall_position[0],
                                   CueBall_position[1]};
    double BallA_position[2] = {CueBall_position[0] + x_distance ,
                                CueBall_position[1] + y_distance };
    double BallB_position[2] = {((double*)(ballB + Ball_position_off))[0],
                                ((double*)(ballB + Ball_position_off))[1]};
    double BallA_Velocity[2] = {x_distance * line_percent,
                                y_distance * line_percent};
    double BallB_Velocity[2] = {0.0l,
                                0.0l};
    Updata_vel_1910990(BallA_position,BallB_position,BallA_Velocity,BallB_Velocity);
    double BallA_run_x_Speed = BallA_Velocity[0];
    double BallA_run_Y_Speed = BallA_Velocity[1];
    double BallB_run_x_Speed = BallB_Velocity[0];
    double BallB_run_y_Speed = BallB_Velocity[1];
    double BallA_run_xy_speed = sqrt(BallA_run_x_Speed * BallA_run_x_Speed + BallA_run_Y_Speed * BallA_run_Y_Speed);
    double BallB_run_xy_speed = sqrt(BallB_run_x_Speed * BallB_run_x_Speed + BallB_run_y_Speed * BallB_run_y_Speed);

    double percent = 0.01;
    double percent_b = 0.01;
    double v90 = 0.0l;
    if ( 250.0 - Moving_time > 0.0l )
        v90 = 250.0 - Moving_time;
    double v91 = v90 / 250.0;
    double v92 = v91 * 10.0 + 10.0;
    double v95 = BallB_run_xy_speed * (BallB_run_xy_speed * BallB_run_xy_speed) * v92 + CUE_PROPERTIES_ACCURACY;
    if ( v95 + -10.0 > 0.01 )
        percent_b = v95 + -10.0;
    if ( BallA_run_xy_speed * v92 + CUE_PROPERTIES_ACCURACY + -10.0 > 0.01 )
        percent = BallA_run_xy_speed * v92 + CUE_PROPERTIES_ACCURACY + -10.0;

    double Ball_run_time = 1.0l / BallA_run_xy_speed;
    double BallB_run_time = 1.0l / BallB_run_xy_speed;

    double BallA_line_X_real_length = BallA_run_x_Speed * Ball_run_time;
    double BallA_line_Y_real_length = BallA_run_Y_Speed * Ball_run_time;

    double BallB_line_Y_real_length = BallB_run_y_Speed * BallB_run_time;
    double BallB_line_X_real_length = BallB_run_x_Speed * BallB_run_time;

    double BallA_line_X_length = BallA_line_X_real_length * percent;
    double BallA_line_Y_length = BallA_line_Y_real_length * percent;
    double BallB_line_X_length = BallB_line_X_real_length * percent_b;
    double BallB_line_Y_length = BallB_line_Y_real_length * percent_b;

    BallBase[0] = BallBase_position[0];
    BallBase[1] = BallBase_position[1];
    BallBase[2] = BallA_position[0];
    BallBase[3] = BallA_position[1];

    BallH[0] = BallB_run_x_Speed;
    BallH[1] = BallB_run_y_Speed;
    ///
    BallA[0] = BallA_position[0];
    BallA[1] = BallA_position[1];
    ////
    ////
    BallA[2] = BallA[0] + BallA_line_X_length;
    BallA[3] = BallA[1] + BallA_line_Y_length;
    ////


    ///
    BallB[0] = BallB_position[0];
    BallB[1] = BallB_position[1];
    ////

    ////
    BallB[2] = BallB[0] + BallB_line_X_length;
    BallB[3] = BallB[1] + BallB_line_Y_length;
    ////
    return;
}
void  EBallHelper::Get_BallA_BallB(float * BallBaseLinePosition, float * BallHPosition,float * BallALinePosition,float * BallBLinePosition,float * BallBRebound_Position,float * Frame_Position, float width ,float height)
{
    if(!handleandroid || inited == false)
        return;
    if(!*(int*)(handleandroid->base + GameRuning_off))
        return;
    safe_read(u_long,GameManager_add,handleandroid->base,GameManager_add_offs)
    //u_long GameManager_add = *(u_long*)(handleandroid->base + GameManager_add_offs);
    if(isValidPtr(GameManager_add))
    {
        safe_read(u_long,VisualCue_add,GameManager_add,mVisualCue_off)
        //u_long VisualCue_add = *(u_long*)(GameManager_add + mVisualCue_off);
        if(isValidPtr(VisualCue_add))
        {
            safe_read(u_long,visualGuide_add,VisualCue_add,visualGuide_off)
            //u_long visualGuide_add = *(u_long*)(VisualCue_add + visualGuide_off);

            if(isValidPtr(visualGuide_add))
            {
                safe_read(unsigned char,isNoMoving,visualGuide_add,isNoMoving_off)
                //unsigned char isNoMoving = *(unsigned char*)(visualGuide_add + isNoMoving_off );
                if(isNoMoving)
                {
//                    double * BallALinePos = (double*)(visualGuide_add + BallALinePos_off );
//                    double * BallBLinePos = (double*)(visualGuide_add + BallBLinePos_off );
                    double Ball_base[4] = {0.0l};
                    double Ball_a[4] = {0.0l};
                    double Ball_b[4] = {0.0l};
                    double Ball_h[4] = {0.0l};
                    float Ball_base_gl[4] = {0.0f};
                    float Ball_a_gl[4] = {0.0f};
                    float Ball_b_gl[4] = {0.0f};
                    MY_get_BallA_BallB_line(visualGuide_add,Ball_base,Ball_h,Ball_a,Ball_b);
                    // 记录x, y的击球力度
                    BallHPosition[0] = Ball_h[0];
                    BallHPosition[1] = Ball_h[1];
                    safe_read(u_long,Table,visualGuide_add,visualGuide_Table_off)
                    //u_long Table = *(u_long*)(visualGuide_add + visualGuide_Table_off);
                    if(!isValidPtr(Table))
                        return;
                    Gl_type * visualTableOrigin =  (Gl_type * )(Table + Table_visualTableOrigin_off);
                    Table_Positon_2_GL_Position(&Ball_base_gl[0],&Ball_base_gl[1],Ball_base[0],Ball_base[1],visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&Ball_base_gl[2],&Ball_base_gl[3],Ball_base[2],Ball_base[3],visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&Ball_a_gl[0],&Ball_a_gl[1],Ball_a[0],Ball_a[1],visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&Ball_a_gl[2],&Ball_a_gl[3],Ball_a[2],Ball_a[3],visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&Ball_b_gl[0],&Ball_b_gl[1],Ball_b[0],Ball_b[1],visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&Ball_b_gl[2],&Ball_b_gl[3],Ball_b[2],Ball_b[3],visualTableOrigin[0],visualTableOrigin[1]);
#ifdef OPENVIP
                    float tableBounds_GL[4] = {0.0f,0.0f,0.0f,0.0f};
                    double * tableBounds = (double * )(Table + Table_tableBounds_off);
                    Table_Positon_2_GL_Position(&tableBounds_GL[0],&tableBounds_GL[1],tableBounds[0]+ball_Radius,tableBounds[1]+ball_Radius,visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&tableBounds_GL[2],&tableBounds_GL[3],tableBounds[2]/2-ball_Radius,tableBounds[3]/2-ball_Radius,visualTableOrigin[0],visualTableOrigin[1]);
                    //右上
                    float sin_a   = (tableBounds_GL[3] - Ball_b_gl[1])/sqrtf(powf(tableBounds_GL[3] - Ball_b_gl[1],2) + powf(tableBounds_GL[2] - Ball_b_gl[0],2));
                    float cos_a   = (tableBounds_GL[2] - Ball_b_gl[0])/sqrtf(powf(tableBounds_GL[3] - Ball_b_gl[1],2) + powf(tableBounds_GL[2] - Ball_b_gl[0],2));
                    //右下
                    float sin_a_1 = (tableBounds_GL[1] - Ball_b_gl[1])/sqrtf(powf(tableBounds_GL[1] - Ball_b_gl[1],2) + powf(tableBounds_GL[2] - Ball_b_gl[0],2));
                    float cos_a_1 = (tableBounds_GL[2] - Ball_b_gl[0])/sqrtf(powf(tableBounds_GL[1] - Ball_b_gl[1],2) + powf(tableBounds_GL[2] - Ball_b_gl[0],2));
                    //左下
                    float sin_a_2 = (tableBounds_GL[1] - Ball_b_gl[1])/sqrtf(powf(tableBounds_GL[0] - Ball_b_gl[0],2) + powf(tableBounds_GL[1] - Ball_b_gl[1],2));
                    float cos_a_2 = (tableBounds_GL[0] - Ball_b_gl[0])/sqrtf(powf(tableBounds_GL[0] - Ball_b_gl[0],2) + powf(tableBounds_GL[1] - Ball_b_gl[1],2));
                    //左上
                    float sin_a_3 = (tableBounds_GL[3] - Ball_b_gl[1])/sqrtf(powf(tableBounds_GL[0] - Ball_b_gl[0],2) + powf(tableBounds_GL[3] - Ball_b_gl[1],2));
                    float cos_a_3 = (tableBounds_GL[0] - Ball_b_gl[0])/sqrtf(powf(tableBounds_GL[0] - Ball_b_gl[0],2) + powf(tableBounds_GL[3] - Ball_b_gl[1],2));

                    float cos_b = (Ball_b_gl[2] - Ball_b_gl[0])/sqrtf(powf(Ball_b_gl[2] - Ball_b_gl[0],2) + powf(Ball_b_gl[3] - Ball_b_gl[1],2));
                    float sin_b = (Ball_b_gl[3] - Ball_b_gl[1])/sqrtf(powf(Ball_b_gl[2] - Ball_b_gl[0],2) + powf(Ball_b_gl[3] - Ball_b_gl[1],2));
                    float tan_b = (Ball_b_gl[3] - Ball_b_gl[1]) / (Ball_b_gl[2] - Ball_b_gl[0]);
                    float ctan_b = (Ball_b_gl[2] - Ball_b_gl[0]) / (Ball_b_gl[3] - Ball_b_gl[1]);
                    float BallBRebound_gl[4]= {0.0,0.0,0.0,0.0};
                    if(Ball_b_gl[3]- Ball_b_gl[1] > 0.0)
                    {
                        if(cos_b > cos_a_3 && cos_b < cos_a)
                        {
                            //MyLOGE("%s 碰撞上边界",__FUNCTION__);
                            BallBRebound_gl[1] = tableBounds_GL[3];
                            BallBRebound_gl[0] = ctan_b *(BallBRebound_gl[1] - Ball_b_gl[1]) + Ball_b_gl[0];
                            BallBRebound_gl[2] = BallBRebound_gl[0]*2 -Ball_b_gl[0];
                            BallBRebound_gl[3] = Ball_b_gl[1];
                        }
                    }
                    if(Ball_b_gl[3]- Ball_b_gl[1] < 0.0)
                    {
                        if(cos_b > cos_a_2 && cos_b < cos_a_1)
                        {
                            //MyLOGE("%s 碰撞下边界",__FUNCTION__);
                            BallBRebound_gl[1] = tableBounds_GL[1];
                            BallBRebound_gl[0] = ctan_b *(BallBRebound_gl[1] - Ball_b_gl[1]) + Ball_b_gl[0];
                            BallBRebound_gl[2] = BallBRebound_gl[0]*2 -Ball_b_gl[0];
                            BallBRebound_gl[3] = Ball_b_gl[1];
                        }
                    }
                    if(Ball_b_gl[2]- Ball_b_gl[0] > 0.0)
                    {

                        if(sin_b > sin_a_1 && sin_b < sin_a)
                        {
                            //MyLOGE("%s 碰撞右边界",__FUNCTION__);
                            BallBRebound_gl[0] = tableBounds_GL[2];
                            BallBRebound_gl[1] = (BallBRebound_gl[0] - Ball_b_gl[0])*tan_b + Ball_b_gl[1];
                            BallBRebound_gl[2] = Ball_b_gl[0];
                            BallBRebound_gl[3] = BallBRebound_gl[1] + (BallBRebound_gl[1] - Ball_b_gl[1]);
                        }
                    }
                    if(Ball_b_gl[2]- Ball_b_gl[0] < 0.0)
                    {
                        if(sin_b > sin_a_2 && sin_b < sin_a_3)
                        {
                            //MyLOGE("%s 碰撞左边界",__FUNCTION__);
                            BallBRebound_gl[0] = tableBounds_GL[0];
                            BallBRebound_gl[1] = (BallBRebound_gl[0] - Ball_b_gl[0])*tan_b + Ball_b_gl[1];
                            BallBRebound_gl[2] = Ball_b_gl[0];
                            BallBRebound_gl[3] = BallBRebound_gl[1] + (BallBRebound_gl[1] - Ball_b_gl[1]);
                        }
                    }
                    GL_Positon_2_Screen_Position(&BallBRebound_Position[0],&BallBRebound_Position[1],BallBRebound_gl[0],BallBRebound_gl[1],width,height);
                    GL_Positon_2_Screen_Position(&BallBRebound_Position[2],&BallBRebound_Position[3],BallBRebound_gl[2],BallBRebound_gl[3],width,height);

#endif
                    //MyLOGE("%s BallA (%lf,%lf,%lf,%lf)",__FUNCTION__,BallALinePos[0],BallALinePos[1],BallALinePos[2],BallALinePos[3]);
                    //MyLOGE("%s Ball_a_gl (%f,%f,%f,%f)",__FUNCTION__,Ball_a_gl[0],Ball_a_gl[1],Ball_a_gl[2],Ball_a_gl[3]);
                    GL_Positon_2_Screen_Position(&BallBaseLinePosition[0],&BallBaseLinePosition[1],Ball_base_gl[0],Ball_base_gl[1],width,height);
                    GL_Positon_2_Screen_Position(&BallBaseLinePosition[2],&BallBaseLinePosition[3],Ball_base_gl[2],Ball_base_gl[3],width,height);
                    GL_Positon_2_Screen_Position(&BallALinePosition[0],&BallALinePosition[1],Ball_a_gl[0],Ball_a_gl[1],width,height);
                    GL_Positon_2_Screen_Position(&BallALinePosition[2],&BallALinePosition[3],Ball_a_gl[2],Ball_a_gl[3],width,height);
                    GL_Positon_2_Screen_Position(&BallBLinePosition[0],&BallBLinePosition[1],Ball_b_gl[0],Ball_b_gl[1],width,height);
                    GL_Positon_2_Screen_Position(&BallBLinePosition[2],&BallBLinePosition[3],Ball_b_gl[2],Ball_b_gl[3],width,height);

                    GL_Positon_2_Screen_Position(&Frame_Position[0],&Frame_Position[1],tableBounds_GL[0],tableBounds_GL[1],width,height);
                    GL_Positon_2_Screen_Position(&Frame_Position[2],&Frame_Position[3],tableBounds_GL[2],tableBounds_GL[3],width,height);

                                       ///MyLOGE("%s BallB (%lf,%lf,%lf,%lf)",__FUNCTION__,BallBLinePos[0],BallBLinePos[1],BallBLinePos[2],BallBLinePos[3]);
//                    GL_Positon_2_Screen_Position(&BallALinePosition[0],&BallALinePosition[1],BallALinePos[0],BallALinePos[1],width,height);
//                    GL_Positon_2_Screen_Position(&BallALinePosition[2],&BallALinePosition[3],BallALinePos[2],BallALinePos[3],width,height);
//                    GL_Positon_2_Screen_Position(&BallBLinePosition[0],&BallBLinePosition[1],BallBLinePos[0],BallBLinePos[1],width,height);
//                    GL_Positon_2_Screen_Position(&BallBLinePosition[2],&BallBLinePosition[3],BallBLinePos[2],BallBLinePos[3],width,height);
                    ///MyLOGE("%s BallALinePosition (%f,%f,%f,%f)",__FUNCTION__,BallALinePosition[0],BallALinePosition[1],BallALinePosition[2],BallALinePosition[3]);
                    ///MyLOGE("%s BallBLinePosition (%f,%f,%f,%f)",__FUNCTION__,BallBLinePosition[0],BallBLinePosition[1],BallBLinePosition[2],BallBLinePosition[3]);
                }
            }

        }
    }
    return;
}
void  EBallHelper::Table_Positon_2_GL_Position(float * GL_x,float * GL_y, double Table_X , double Table_Y,float Origin_x,float Origin_y)
{
    double proportion = 1.7007874;
    safe_read(int,key,handleandroid->base,key_off)
    //int key = *(int *)(handleandroid->base + key_off);
    if(key == 1)
    {
        float proportionbase = 0.0f;
        safe_readex(float,proportionbase,handleandroid->base,proportion_off)
        proportion = ((proportionbase + -1.3333) * 1.32) + 3.11811024;
        // LOGE("[Table_Positon_2_GL_Position] - proportionbase:%f, proportion:%f", proportionbase,proportion);
        //proportion = *(float *)(handleandroid->base + proportion_off);
    }

    if(proportion != 0.0)
    {
        *GL_x = Origin_x + (Table_X * proportion);
        *GL_y = Origin_y + (Table_Y * proportion);
    }
    return;
}
void  EBallHelper::Get_Rebound_line(float * Rebound_line_s,float width ,float height)
{

    if(!handleandroid || inited == false)
        return;
    if(!*(int*)(handleandroid->base + GameRuning_off))
        return;
    safe_read(u_long,GameManager_add,handleandroid->base,GameManager_add_offs)
    //u_long GameManager_add = *(u_long*)(handleandroid->base + GameManager_add_offs);
    if(isValidPtr(GameManager_add))
    {
        //u_long VisualCue_add = *(u_long*)(GameManager_add + mVisualCue_off);
        safe_read(u_long,VisualCue_add,GameManager_add,mVisualCue_off)
        if(isValidPtr(VisualCue_add))
        {
            safe_read(u_long,visualGuide_add,VisualCue_add,visualGuide_off)
            //u_long visualGuide_add = *(u_long*)(VisualCue_add + visualGuide_off);

            if(isValidPtr(visualGuide_add))
            {
                safe_read(unsigned char,isNoMoving,visualGuide_add,isNoMoving_off)
                //unsigned char isNoMoving = *(unsigned char*)(visualGuide_add + isNoMoving_off );
                if(isNoMoving)
                {
                    safe_read(double,aimAngle,visualGuide_add,aimAngle_off)
                    //double aimAngle = *(double *)(visualGuide_add + aimAngle_off );
                    double * CueBall_mov_linePos = (double*)(visualGuide_add + CueBall_mov_line_off );
                    double  Rebound_line[4]={0.0l,0.0l,0.0l,0.0l};
                    double * BallALinePos = (double*)(visualGuide_add + BallALinePos_off );
                    double * BallBLinePos = (double*)(visualGuide_add + BallBLinePos_off );
                    Rebound_line[0] = CueBall_mov_linePos[2];
                    Rebound_line[1] = CueBall_mov_linePos[3];
                    safe_read(u_long,Table,visualGuide_add,visualGuide_Table_off)
                    //u_long Table = *(u_long*)(visualGuide_add + visualGuide_Table_off);
                    if(!isValidPtr(Table))
                        return;
                    Gl_type * visualTableOrigin =  (Gl_type * )(Table + Table_visualTableOrigin_off);
                    double * tableBounds = (double * )(Table + Table_tableBounds_off);

                    float tableBounds_GL[4] = {0.0f,0.0f,0.0f,0.0f};
                    Table_Positon_2_GL_Position(&tableBounds_GL[0],&tableBounds_GL[1],tableBounds[0]+ball_Radius,tableBounds[1]+ball_Radius,visualTableOrigin[0],visualTableOrigin[1]);
                    Table_Positon_2_GL_Position(&tableBounds_GL[2],&tableBounds_GL[3],tableBounds[2]/2-ball_Radius,tableBounds[3]/2-ball_Radius,visualTableOrigin[0],visualTableOrigin[1]);
                    if(BallALinePos[0] == 0.0l && BallBLinePos[0] == 0.0l)
                    {
                        if(fabs(Rebound_line[1] - tableBounds_GL[3]) < 0.001l)
                        {
                            ////上边界碰撞
                            Rebound_line[2] = Rebound_line[0] + (1000.0*cos(aimAngle));
                            Rebound_line[3] = Rebound_line[1] - (1000.0*sin(aimAngle));
                        }else if(fabs(Rebound_line[1] - tableBounds_GL[1]) < 0.001l)
                        {
                            ////下边界碰撞
                            Rebound_line[2] = Rebound_line[0] + (1000.0*cos(aimAngle));
                            Rebound_line[3] = Rebound_line[1] - (1000.0*sin(aimAngle));

                        }else if(fabs(Rebound_line[0] - tableBounds_GL[0]) < 0.001l )
                        {
                            ////左边界碰撞
                            Rebound_line[2] = Rebound_line[0] - (1000.0*cos(aimAngle));
                            Rebound_line[3] = Rebound_line[1] + (1000.0*sin(aimAngle));
                        }else if(fabs(Rebound_line[0] - tableBounds_GL[2]) < 0.001l)
                        {
                            ////右边界碰撞
                            Rebound_line[2] = Rebound_line[0] - (1000.0*cos(aimAngle));
                            Rebound_line[3] = Rebound_line[1] + (1000.0*sin(aimAngle));
                        } else
                        {
                            Rebound_line_s [0] = 0;
                            Rebound_line_s [1] = 0;
                            Rebound_line_s [2] = 0;
                            Rebound_line_s [3] = 0;
                            return;
                        }
                        GL_Positon_2_Screen_Position(&Rebound_line_s[0],&Rebound_line_s[1],Rebound_line[0],Rebound_line[1],width,height);
                        GL_Positon_2_Screen_Position(&Rebound_line_s[2],&Rebound_line_s[3],Rebound_line[2],Rebound_line[3],width,height);
                        //MyLOGE("%s Rebound_line_s (%lf,%lf,%lf,%lf)",__FUNCTION__,Rebound_line_s[0],Rebound_line_s[1],Rebound_line_s[2],Rebound_line_s[3]);
                    }
                }
            }

        }
    }
    return;
}

void  EBallHelper::init_dataBase()
{

    unsigned char *pCode = 0;
    inited = false;
    if(!handleandroid)
        return;
    ball_Radius = 3.800475;
#if defined(__LP64__)
    pCode = (unsigned char *)(handleandroid->base + 0x2A8BE50);
    unsigned char ByteCode[16]  ={0x02,0x00,0x00,0x14,0xF3,0x03,0x00,0xAA,0xE0,0x13,0x40,0xF9,0x40,0x00,0x00,0xB4};//4.5.2
    unsigned char ByteCode1[16]  ={0xE0,0x03,0x14,0xAA,0xE1,0x03,0x13,0xAA,0xE8,0x02,0x22,0x94,0xE3,0x03,0x00,0xAA};//4.6.0
    unsigned char ByteCode2[16]  ={0x16,0x03,0x08,0x8B,0xE0,0x03,0x15,0xAA,0xE1,0x03,0x16,0xAA,0xDA,0x04,0x22,0x94};//4.6.1 ——2
    ///以上版本已经强更

    unsigned char ByteCode3[16]  ={0xFD,0x7B,0x43,0xA9,0xF4,0x4F,0x42,0xA9,0xF6,0x57,0x41,0xA9,0xF7,0x07,0x44,0xF8};//4.6.2 2170    //gx
    unsigned char ByteCode4[16]  ={0xFF,0xC3,0x01,0x91,0xC0,0x03,0x5F,0xD6,0xB2,0xE9,0xE1,0x97,0xF3,0x03,0x00,0xAA};//4.7.5 2182    //gx
    unsigned char ByteCode5[16]  ={0xF3,0x0F,0x1E,0xF8,0xFD,0x7B,0x01,0xA9,0xFD,0x43,0x00,0x91,0xF3,0x03,0x00,0xAA};//4.7.7 2188    //gx

    unsigned char ByteCode6[16]  ={0xE8,0x03,0x1F,0xAA,0x09,0x20,0x00,0x91,0x4A,0xD1,0x04,0x91,0xE0,0x03,0x12,0xA9};//4.8.0         //已经强制更新
    unsigned char ByteCode7[16]  ={0x7F,0x0A,0x00,0xF9,0xE0,0x03,0x1D,0x32,0xA5,0x23,0x43,0x94,0xAA,0x9B,0x00,0xF0};//4.8.1 2216    //已经强制更新

    unsigned char ByteCode8[16]  ={0xE0,0x0F,0x1D,0x32,0x21,0x25,0x43,0x94,0xCA,0x9B,0x00,0x90,0xE8,0x03,0x1F,0xAA};//4.8.2 2221    //gx
    unsigned char ByteCode9[16]  ={0x1F,0x21,0x00,0xF1,0x81,0xFF,0xFF,0x54,0xE9,0x07,0x02,0xF9,0xE9,0x63,0x10,0x91};//4.8.3 2223    //gx
    unsigned char ByteCode10[16]  ={0xE0,0x23,0x40,0xF9,0x60,0x01,0x00,0xB4,0xE8,0x27,0x40,0xF9,0x1F,0x01,0x00,0xEB};//4.8.4 2224   //gx
    unsigned char ByteCode11[16]  ={0xE0,0x23,0x40,0xF9,0x60,0x01,0x00,0xB4,0xE8,0x27,0x40,0xF9,0x1F,0x01,0x00,0xEB};//4.8.5 2238   //gx
    unsigned char ByteCode12[16]  ={0xC0,0x03,0x5F,0xD6,0xF5,0x0F,0x1D,0xF8,0xF4,0x4F,0x01,0xA9,0xFD,0x7B,0x02,0xA9,};//4.9.0 2246   //gx
    unsigned char ByteCode13[16]  ={0x20,0xC3,0x00,0x90,0x00,0xE0,0x3D,0x91,0xC0,0x03,0x5F,0xD6,0xAF,0xAE,0x39,0x14,};//4.9.0 2264   //gx

    unsigned char ByteCode14[16]  ={0x08,0x21,0x3C,0x91,0x08,0x41,0x00,0x91,0x28,0x00,0x00,0xF9,0xC0,0x03,0x5F,0xD6,};//4.9.1 2273   //gx
    unsigned char ByteCode15[16]  ={0x1F,0x01,0x09,0xEB,0xA1,0x00,0x00,0x54,0xFD,0x7B,0x43,0xA9,0xF3,0x13,0x40,0xF9,};//5.0.0 2296   //gx
    unsigned char ByteCode16[16]  ={0x09,0xD0,0x00,0xD0,0x29,0xC1,0x46,0xF9,0xFF,0x43,0x00,0x39,0x08,0x41,0x00,0x91,};//5.0.1 2299   //gx
    unsigned char ByteCode17[16]  ={0x61,0x36,0x40,0xF9,0xA1,0x00,0x00,0xB5,0x88,0xD1,0x00,0xF0,0x08,0xDD,0x42,0xF9,};//5.1.0 2309   //gx
    unsigned char ByteCode18[16]  ={0xE3,0x03,0x08,0xAA,0xF3,0x03,0x00,0xAA,0xE9,0x17,0x00,0xF9,0x18,0x00,0x00,0x94,};//5.2.0 2332   //gx
    unsigned char ByteCode19[16]  ={0x88,0x1E,0x40,0xF9,0xE9,0x03,0x00,0x32,0x69,0x42,0x00,0x39,0xFD,0x7B,0x42,0xA9,};//5.2.1 2333   //gx
    unsigned char ByteCode20[16]  ={0x88,0x1E,0x40,0xF9,0xE9,0x03,0x00,0x32,0x69,0x42,0x00,0x39,0xFD,0x7B,0x42,0xA9,};//5.2.2 2336

    unsigned char ByteCode21[16]  ={0xE0,0x01,0x11,0x8B,0x1F,0x04,0x00,0xF1,0xE0,0x03,0x0F,0xAA,0x61,0xFD,0xFF,0x54};//5.2.3 2342
    unsigned char ByteCode22[16]  ={0xBF,0xFE,0x00,0xA9,0xBF,0x02,0x00,0xF9,0x1A,0xBB,0xE1,0x97,0xE2,0x03,0x00,0xAA,};//5.2.4 2352
    unsigned char ByteCode23[16]  ={0xF4,0xE3,0xE1,0x97,0xE2,0x03,0x00,0xAA,0xE0,0x03,0x13,0xAA,0xE1,0x03,0x15,0xAA,}; //5.2.5 2369
    unsigned char ByteCode24[16]  ={0xE0,0x01,0x11,0x8B,0x1F,0x04,0x00,0xF1,0xE0,0x03,0x0F,0xAA,0x61,0xFD,0xFF,0x54,};// 5.2.6 2370

    unsigned char ByteCode25[16]  ={0xE9,0x03,0x29,0xAA,0x29,0xF5,0x7E,0x92,0x08,0x01,0x09,0x8B,0xE8,0x97,0x00,0xF9,};//5.30 2384
    unsigned char ByteCode26[16]  ={0xE8,0xF7,0x00,0xF9,0xDE,0x37,0x45,0x94,0xE0,0x03,0x41,0xF9,0x60,0x01,0x00,0xB4,};//5.30 2393
    unsigned char ByteCode27[16]  ={0xE8,0xF7,0x00,0xF9,0xCB,0x32,0x45,0x94,0xE0,0x03,0x41,0xF9,0x60,0x01,0x00,0xB4,};//5.30 2392
    unsigned char ByteCode28[16]  ={0xE8,0xE7,0x00,0xF9,0x49,0x35,0x45,0x94,0xE0,0xF3,0x40,0xF9,0x60,0x01,0x00,0xB4,};//5.30 2391
    unsigned char ByteCode29[16]  ={0x08,0x11,0x00,0x91,0x1F,0x21,0x00,0xF1,0x81,0xFF,0xFF,0x54,0xE9,0x17,0x00,0xF9,};//5.30 2388
    unsigned char ByteCode30[16]  ={0xA8,0x6A,0x01,0xB0,0xE9,0x03,0x4C,0xB2,0x09,0x1D,0x04,0xF9,0xA9,0x00,0xE8,0xD2,};//5.3.0 2396
    unsigned char ByteCode31[16]  ={0xE0,0xC3,0x40,0xF9,0x60,0x01,0x00,0xB4,0xE8,0xC7,0x40,0xF9,0x1F,0x01,0x00,0xEB,};//5.3.1 2400
    unsigned char ByteCode32[16]  ={0xF5,0x07,0x1E,0x32,0x00,0x02,0x00,0x14,0xF3,0x03,0x00,0xAA,0xF4,0x03,0x00,0x32,};//5.40 2407
    unsigned char ByteCode33[16]  ={0xFD,0x43,0x00,0x91,0x13,0xD8,0x00,0xD0,0x73,0x46,0x47,0xF9,
                                    0x60,0x02,0x40,0xF9,};//5.41 2413
    unsigned char ByteCode34[16]  ={0xE8,0x00,0x08,0x36,0x88,0x22,0x40,0xB9,0x69,0x32,0x40,0xB9,
                                    0x08,0x01,0x1F,0x32,};//5.42 2419
    unsigned char ByteCode35[16]  ={0xE8,0x00,0x08,0x36,0x88,0x22,0x40,0xB9,0x69,0x32,0x40,0xB9,
                                    0x08,0x01,0x1F,0x32,};//5.43 2421

    unsigned char ByteCode36[16]   ={0x28,0xDA,0x00,0x90,0x08,0x0D,0x46,0xF9,0xE0,0x07,0x1B,0x32,
                                     0x13,0x01,0x00,0xF9,};//5.45 2427
    unsigned char ByteCode37[16]   ={0xE0,0x03,0x14,0xAA,0xE1,0x03,0x16,0xAA,0x00,0x01,0x3F,0xD6,
                                     0xC8,0x65,0x00,0xB0,};//5.51 2445
    unsigned char ByteCode38[16]  ={0xE0,0x03,0x14,0xAA,0x89,0xA7,0x1B,0x94,0xE1,0x03,0x18,0xAA,
                                    0xF4,
                                    0x03,0x00,0xAA,};//5.5.2 2448
    unsigned char ByteCode39[16]  ={0x28,0xDA,0x00,0x90,0x08,0x0D,0x46,0xF9,0xE0,0x07,0x1B,0x32,
                                    0x13,0x01,0x00,0xF9,};//5.4.6 2451
    unsigned char ByteCode40[16]  ={0x21,0x24,0x44,0xF9,0xCD,0x4B,0xE4,0x97,0x81,0xA8,0x00,0xB0,
                                    0x21,0xCC,0x40,0xF9,};//5.5.4 没有校正平板
    unsigned char ByteCode41[16]  ={0x42,0xD7,0x00,0x90,0x42,0xA0,0x02,0x91,0x03,0x00,0x00,0x14,
                                    0x42,0xD7,0x00,0x90,};//5.5.5
    unsigned char ByteCode42[16]  ={0xE0,0x03,0x17,0xAA,0xE1,0x03,0x16,0xAA,0x00,0x01,0x3F,0xD6,
                                    0x77,0x43,0x19,0x91,};//5.5.6
    unsigned char ByteCode43[16] = {0xE8, 0x2F, 0x40, 0xF9, 0xEB, 0x23, 0x01, 0x91, 0x49, 0x01,
                                    0x89, 0x9A, 0x6A, 0x01, 0x40, 0xB2,};//5.6.1
    if(memcmp(pCode, ByteCode, sizeof(ByteCode)) == 0)
    {
        GameManager_add_offs = 0x4B238F0;
        mVisualCue_off   = 0x438;
        visualGuide_off  = 0x3F0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off = 0xB8;
        BallBLinePos_off = 0xD8;
        isNoMoving_off = 0x30;
        aimAngle_off = 0x28;

        visualGuide_Table_off = 0;
        Table_visualTableOrigin_off = 0x4D8;
        Table_tableBounds_off = 0x488 ;

        key_off = 0x4DD64E8;
        proportion_off = 0x4E48238;

        GL_width_off  = 0x47DE3A0;
        GL_height_off = 0x47DE3A8;

        virtureCueBall_off = 0x8;
        isKindOfClass_off = 0x32;
        Ball_position_off  = 0x20;
        Ball_Velocity_off  = 0x30;
        getCueBall_func_off = 0x2CB3B90;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2CB5E90;
        Collision_time_off = 0x8;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4C93550;
        CUE_Fource_data_off = 0x4D38A98;
        BallBallCollision_ballB_off = 0x20;
        visualGuide_currtype_off = 0x20;
        Ball_Type = 0x88;

        class_str_data_off = 0x4659160;
        isKindOfClass_str_data_off = 0x4659130;

        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x30E91DC);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x30EBB4C);
        GameRuning_off = 0x4DE0CF0;
        inited = true;
    } else if(memcmp(pCode, ByteCode1, sizeof(ByteCode1)) == 0)
    {
        GameManager_add_offs = 0x4E74008;
        mVisualCue_off   = 0x440;

        visualGuide_off  = 0x3F8;

        CueBall_mov_line_off = 0x98;
        BallALinePos_off = 0xB8;
        BallBLinePos_off = 0xD8;
        isNoMoving_off = 0x30;
        aimAngle_off = 0x28;

        visualGuide_Table_off = 0;
        Table_visualTableOrigin_off = 0x4E0;
        Table_tableBounds_off = 0x490 ;

        key_off = 0x514F978;
        proportion_off = 0x51C1898;

        GL_width_off  = 0x4B23AC8+0x18;
        GL_height_off = 0x4B23AC8+0x20;

        virtureCueBall_off = 0x8;
        isKindOfClass_off = 0x32;
        Ball_position_off  = 0x20;
        Ball_Velocity_off  = 0x30;
        getCueBall_func_off = 0x2EBF018;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2EC1318;
        Collision_time_off = 0x8;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4FEE400;
        CUE_Fource_data_off = 0x50AE828;
        BallBallCollision_ballB_off = 0x20;
        visualGuide_currtype_off = 0x20;///-----------------
        Ball_Type = 0x88;

        class_str_data_off = 0x4998830;
        isKindOfClass_str_data_off = 0x4998910;

        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x330A088);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x330C9F8);
        GameRuning_off = 0x515A180;
        inited = true;
    }
    else if(memcmp(pCode, ByteCode2, sizeof(ByteCode2)) == 0)
    {
        GameManager_add_offs = 0x4E75008;
        mVisualCue_off   = 0x440;

        visualGuide_off  = 0x3F8;

        CueBall_mov_line_off = 0x98;
        BallALinePos_off = 0xB8;
        BallBLinePos_off = 0xD8;
        isNoMoving_off = 0x30;
        aimAngle_off = 0x28;

        visualGuide_Table_off = 0;
        Table_visualTableOrigin_off = 0x4E0;
        Table_tableBounds_off = 0x490 ;

        key_off = 0x5150978;
        proportion_off = 0x51C2898;

        GL_width_off  = 0x4B24AC8+0x18;
        GL_height_off = 0x4B24AC8+0x20;

        virtureCueBall_off = 0x8;
        isKindOfClass_off = 0x32;
        Ball_position_off  = 0x20;
        Ball_Velocity_off  = 0x30;
        getCueBall_func_off = 0x2EBF874;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2EC1B74;
        Collision_time_off = 0x8;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4FEF400;
        CUE_Fource_data_off = 0x50AF828;
        BallBallCollision_ballB_off = 0x20;
        visualGuide_currtype_off = 0x20;///-----------------
        Ball_Type = 0x88;

        class_str_data_off = 0x49998A0;
        isKindOfClass_str_data_off = 0x4999870;

        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x330A850);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x330D1C4);
        GameRuning_off = 0x515B180;
        inited = true;
    }
    else if(memcmp(pCode, ByteCode3, sizeof(ByteCode3)) == 0)
    { //32
        GameManager_add_offs = 0x4EB23F0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3328264);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x332ABD8);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x2FC468C;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x2FC4ED0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;

        visualGuide_currtype_off    = 0x20;
//        update_visualGuide    = 0x2FC4ED0;
//GetKeyOff_call 0x320438c
        key_off    = 0x5192158;
//j_getyph 0x30a30e4
//getyph   = 0x348B0C4;
        proportion_off    = 0x52047B8;
//str_datBase 0x49d50c0
        class_str_data_off = 0x49D51F0;
        isKindOfClass_str_data_off = 0x49D51E0;
        CUE_Fource_data_off    = 0x50F0858;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;

        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x2EDEFBC;
        getCueBall_func_off    = 0x2EDCCB8;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x88;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        GL_width_off  = 0x4B61A28+0x18;
        GL_height_off = 0x4B61A28+0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x502EE70;
        GameRuning_off = 0x519C960;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x88;
        Ball_State    = 0x8C;
        indexOfObject_func_off    = 0x3338B44;
        count_func_off    = 0x3338278;
        objectAtIndex_func_off    = 0x3338288;
        inited = true;
    }
    else if(memcmp(pCode, ByteCode4, sizeof(ByteCode4)) == 0)
    {
        GameManager_add_offs = 0x51C9560;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3560C08);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3563578);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x31F3718;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x31F3F5C;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//        update_visualGuide    = 0x31F3F5C;
//GetKeyOff_call 0x343cf38
        key_off    = 0x54D6C88;
//j_getyph 0x32db438
//getyph   = 0x36C397C;
        proportion_off    = 0x55492E8;
//str_datBase 0x4ce6f70
        class_str_data_off = 0x4CE6F70;
        isKindOfClass_str_data_off = 0x4CE6FC0;
        CUE_Fource_data_off    = 0x5432988;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x30E69AC;
        getCueBall_func_off    = 0x30E46AC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x88;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x338A1A4;
        GL_width_off    = 0x4E775A8 + 0x18;
        GL_height_off   = 0x4E775A8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x534F7B0;
        GameRuning_off = 0x54E1490;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x88;
        Ball_State    = 0x8C;
        indexOfObject_func_off    = 0x35714D4;
        count_func_off    = 0x3570C08;
        objectAtIndex_func_off    = 0x3570C18;
        inited = true;
    }else if(memcmp(pCode, ByteCode5, sizeof(ByteCode5)) == 0)
    {
        GameManager_add_offs = 0x51CB9A0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3561F34);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x35648A4);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x31F47A8;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x31F4FE4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x31F4FE4;
//GetKeyOff_call 0x343e208
        key_off    = 0x54D8FA8;
//j_getyph 0x32dc660
//getyph   = 0x36C4CA8;
        proportion_off    = 0x554B608;
//str_datBase 0x4ce93b0
        class_str_data_off = 0x4CE94B0;
        isKindOfClass_str_data_off = 0x4CE9420;
        CUE_Fource_data_off    = 0x5434CA8;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x30E795C;
        getCueBall_func_off    = 0x30E565C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x88;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x338B48C;
        GL_width_off    = 0x4E799E8 + 0x18;
        GL_height_off   = 0x4E799E8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5351B10;
        GameRuning_off = 0x54E37B0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x88;
        Ball_State    = 0x8C;
        indexOfObject_func_off    = 0x3572800;
        count_func_off    = 0x3571F34;
        objectAtIndex_func_off    = 0x3571F44;
        inited = true;
    }else if(memcmp(pCode, ByteCode6, sizeof(ByteCode6)) == 0)
    {
        GameManager_add_offs = 0x5429B30;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36FD6E0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3700050);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x3383924;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x3384168;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x3384168;
//GetKeyOff_call 0x35d8ea0
        key_off    = 0x574E5E0;
//j_getyph 0x34734fc
//getyph   = 0x3868B74;
        proportion_off    = 0x57C0EF8;
//str_datBase 0x4f30010
        class_str_data_off = 0x4F30020;
        isKindOfClass_str_data_off = 0x4F30050;
        CUE_Fource_data_off    = 0x56A7C58;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x327225C;
        getCueBall_func_off    = 0x326FF5C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x35221F8;
        GL_width_off    = 0x50C69F8 + 0x18;
        GL_height_off   = 0x50C69F8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x55B9BF8;
        GameRuning_off = 0x5758DE8;
        inited = true;
    }else if(memcmp(pCode, ByteCode7, sizeof(ByteCode7)) == 0)
    {
        GameManager_add_offs = 0x548B7F0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x374212C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3744A9C);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x33C45B8;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x33C4DFC;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x33C4DFC;
//GetKeyOff_call 0x361d890
        key_off    = 0x57B47E0;
//j_getyph 0x34b5688
//getyph   = 0x38ADF40;
        proportion_off    = 0x5827118;
//str_datBase 0x4f8f150
        class_str_data_off = 0x4F8F2A0;
        isKindOfClass_str_data_off = 0x4F8F260;
        CUE_Fource_data_off    = 0x570DBA8;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x32B271C;
        getCueBall_func_off    = 0x32B041C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x3564388;
        GL_width_off    = 0x5126718 + 0x18;
        GL_height_off   = 0x5126718 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x561C948;
        GameRuning_off = 0x57BEFE8;
        inited = true;
    }else if(memcmp(pCode, ByteCode8, sizeof(ByteCode8)) == 0)
    {
        GameManager_add_offs = 0x548B820;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3742718);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3745088);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x33C4BA8;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x33C53E4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x33C53E4;
//GetKeyOff_call 0x361de7c
        key_off    = 0x57B4810;
//j_getyph 0x34b5c74
//getyph   = 0x38AE52C;
        proportion_off    = 0x5827148;
//str_datBase 0x4f8f180
        class_str_data_off = 0x4F8F2D0;
        isKindOfClass_str_data_off = 0x4F8F290;
        CUE_Fource_data_off    = 0x570DBD8;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x32B2D58;
        getCueBall_func_off    = 0x32B0A58;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0xA0;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x3564974;
        GL_width_off    = 0x5126748 + 0x18;
        GL_height_off   = 0x5126748 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x561C978;
        GameRuning_off = 0x57BF018;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0xA0;
        Ball_State    = 0xA4;
        indexOfObject_func_off    = 0x3752FE4;
        count_func_off    = 0x3752718;
        objectAtIndex_func_off    = 0x3752728;
        inited = true;
    }else if(memcmp(pCode, ByteCode9, sizeof(ByteCode9)) == 0)
    {
        GameManager_add_offs = 0x548A7A0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3741BEC);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x374455C);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x33C41CC;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x33C4A10;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x33C4A10;
//GetKeyOff_call 0x361d4a0
        key_off    = 0x57B3790;
//j_getyph 0x34b5314
//getyph   = 0x38AD8B8;
        proportion_off    = 0x58260C8;
//str_datBase 0x4f8e100
        class_str_data_off = 0x4F8E200;
        isKindOfClass_str_data_off = 0x4F8E1C0;
        CUE_Fource_data_off    = 0x570CB58;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x32B2280;
        getCueBall_func_off    = 0x32AFF80;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x3564008;
        GL_width_off    = 0x51256C8 + 0x18;
        GL_height_off   = 0x51256C8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x561B8F8;
        GameRuning_off = 0x57BDF98;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        indexOfObject_func_off    = 0x3752494;
        count_func_off    = 0x3751BC8;
        objectAtIndex_func_off    = 0x3751BD8;
        inited = true;
    }else if(memcmp(pCode, ByteCode10, sizeof(ByteCode10)) == 0 && !(strstr(handleandroid->soname,"-2238.so")))
    {
        GameManager_add_offs = 0x547F230;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x373AE1C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x373D78C);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x33BD2E4;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x33BDB24;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x33BDB24;
//GetKeyOff_call 0x3616580
        key_off    = 0x57A8200;
//j_getyph 0x34ae378
//getyph   = 0x38A6C30;
        proportion_off    = 0x581AB38;
//str_datBase 0x4f83c50
        class_str_data_off = 0x4F83D50;
        isKindOfClass_str_data_off = 0x4F83D60;
        CUE_Fource_data_off    = 0x57015C8;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x32AB6F8;
        getCueBall_func_off    = 0x32A93FC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x355D078;
        GL_width_off    = 0x511B218 + 0x18;
        GL_height_off   = 0x511B218 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5610368;
        GameRuning_off = 0x57B2A08;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        indexOfObject_func_off    = 0x374B6E8;
        count_func_off    = 0x374AE1C;
        objectAtIndex_func_off    = 0x374AE2C;
        inited = true;
    }else if(memcmp(pCode, ByteCode11, sizeof(ByteCode11)) == 0 && (strstr(handleandroid->soname,"-2238.so")))
    {
        GameManager_add_offs = 0x547F230;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x373A63C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x373CFB0);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x33BCAC8;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x33BD308;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x33BD308;
//GetKeyOff_call 0x3615d78
        key_off    = 0x57A8200;
//j_getyph 0x34adb74
//getyph   = 0x38A6430;
        proportion_off    = 0x581AB38;
//str_datBase 0x4f83c50
        class_str_data_off = 0x4F83D50;
        isKindOfClass_str_data_off = 0x4F83D60;
        CUE_Fource_data_off    = 0x57015C8;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x32AAD80;
        getCueBall_func_off    = 0x32A8A84;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x355C88C;
        GL_width_off    = 0x511B218 + 0x18;
        GL_height_off   = 0x511B218 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5610368;
        GameRuning_off = 0x57B2A08;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        indexOfObject_func_off    = 0x374AF44;
        count_func_off    = 0x374A678;
        objectAtIndex_func_off    = 0x374A688;
        inited = true;
    }else if(memcmp(pCode, ByteCode12, sizeof(ByteCode12)) == 0 && (strstr(handleandroid->soname,"-2246.so")))
    {
        GameManager_add_offs = 0x51123A8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x34DE0AC);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x34E0A1C);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x3167130;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x3167970;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x3167970;
//GetKeyOff_call 0x33b8c08
        key_off    = 0x5400C10;
//j_getyph 0x3250360
//getyph   = 0x364E170;
        proportion_off    = 0x5472F48;
//str_datBase 0x4c6c658
        class_str_data_off = 0x4C6C6D8;
        isKindOfClass_str_data_off = 0x4C6C768;
        CUE_Fource_data_off    = 0x536A2A0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3052494;
        getCueBall_func_off    = 0x30501CC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x32FF54C;
        GL_width_off    = 0x4DD5D68 + 0x18;
        GL_height_off   = 0x4DD5D68 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x52828F8;
        GameRuning_off = 0x540A990;
        indexOfObject_func_off    = 0x34EE948;
        count_func_off    = 0x34EE08C;
        objectAtIndex_func_off    = 0x34EE09C;
        inited = true;
    }else if(memcmp(pCode, ByteCode13, sizeof(ByteCode13)) == 0 && (strstr(handleandroid->soname,"-2264.so")))
    {
        GameManager_add_offs = 0x5125FE0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x34E056C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x34E2EDC);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x3168D10;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x3169550;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x3169550;
//GetKeyOff_call 0x33bb084
        key_off    = 0x5414120;
//j_getyph 0x3252844
//getyph   = 0x3650630;
        proportion_off    = 0x5486458;
//str_datBase 0x4c80a08
        class_str_data_off = 0x4C80A88;
        isKindOfClass_str_data_off = 0x4C80B28;
        CUE_Fource_data_off    = 0x537D5B0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3052D08;
        getCueBall_func_off    = 0x3050A40;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x3301A94;
        GL_width_off    = 0x4DEA588 + 0x18;
        GL_height_off   = 0x4DEA588 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5296190;
        GameRuning_off = 0x541DEA0;
        indexOfObject_func_off    = 0x34F0E08;
        count_func_off    = 0x34F054C;
        objectAtIndex_func_off    = 0x34F055C;
        inited = true;
    }else if(memcmp(pCode, ByteCode14, sizeof(ByteCode14)) == 0 && (strstr(handleandroid->soname,"-2273.so")))
    {
        GameManager_add_offs = 0x5127010;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x34E0D3C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x34E36AC);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x31694E0;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x3169D20;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x3169D20;
//GetKeyOff_call 0x33bb854
        key_off    = 0x54151B0;
//j_getyph 0x3253014
//getyph   = 0x3650E00;
        proportion_off    = 0x54874E8;
//str_datBase 0x4c819f8
        class_str_data_off = 0x4C81A78;
        isKindOfClass_str_data_off = 0x4C81B18;
        CUE_Fource_data_off    = 0x537E640;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x30534F8;
        getCueBall_func_off    = 0x3051230;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x3302264;
        GL_width_off    = 0x4DEB578 + 0x18;
        GL_height_off   = 0x4DEB578 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x52971F0;
        GameRuning_off = 0x541EF30;
        indexOfObject_func_off    = 0x34F15D8;
        count_func_off    = 0x34F0D1C;
        objectAtIndex_func_off    = 0x34F0D2C;
        inited = true;
    }else if(memcmp(pCode, ByteCode15, sizeof(ByteCode15)) == 0 && (strstr(handleandroid->soname,"-2296.so")))
    {
        GameManager_add_offs = 0x5257EE8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x35AF388);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x35B1CF8);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x3231F6C;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x32327A4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x32327A4;
//GetKeyOff_call 0x3489e8c
        key_off    = 0x5555C78;
//j_getyph 0x331f33c
//getyph   = 0x371DA08;
        proportion_off    = 0x55C7DD8;
//str_datBase 0x4d95c48
        class_str_data_off = 0x4D95C68;
        isKindOfClass_str_data_off = 0x4D95D28;
        CUE_Fource_data_off    = 0x54B89E0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x311A89C;
        getCueBall_func_off    = 0x31185D4;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x33CE9F0;
        GL_width_off    = 0x4F0BC08 + 0x18;
        GL_height_off   = 0x4F0BC08 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x53C8E60;
        GameRuning_off = 0x555F9F8;
        indexOfObject_func_off    = 0x35BFC24;
        count_func_off    = 0x35BF368;
        objectAtIndex_func_off    = 0x35BF378;
        inited = true;
    }else if(memcmp(pCode, ByteCode16, sizeof(ByteCode16)) == 0 && (strstr(handleandroid->soname,"-2299.so")))
    {
        GameManager_add_offs = 0x529B128;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x35E163C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x35E3FAC);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x32635A8;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x3263DE4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x3263DE4;
//GetKeyOff_call 0x34bc120
        key_off    = 0x55A2E78;
//j_getyph 0x33515d0
//getyph   = 0x374FCBC;
        proportion_off    = 0x5614FD8;
//str_datBase 0x4dd5688
        class_str_data_off = 0x4DD5778;
        isKindOfClass_str_data_off = 0x4DD5708;
        CUE_Fource_data_off    = 0x5504100;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x314B680;
        getCueBall_func_off    = 0x31493BC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x3400C84;
        GL_width_off    = 0x4F4D318 + 0x18;
        GL_height_off   = 0x4F4D318 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x540F790;
        GameRuning_off = 0x55ACBF8;
        indexOfObject_func_off    = 0x35F1ED8;
        count_func_off    = 0x35F161C;
        objectAtIndex_func_off    = 0x35F162C;
        inited = true;
    }else if(memcmp(pCode, ByteCode17, sizeof(ByteCode17)) == 0 && (strstr(handleandroid->soname,"-2309.so")))
    {
        GameManager_add_offs = 0x52D53B8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x360A430);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x360CDA0);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x328ADC8;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x328B600;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x328B600;
//GetKeyOff_call 0x34e4748
        key_off    = 0x44C1FFF;
//j_getyph 0x337930c
//getyph   = 0x3779690;
        proportion_off    = 0x5650C28;
//str_datBase 0x4e0ec68
        class_str_data_off = 0x4E0ECF8;
        isKindOfClass_str_data_off = 0x4E0EDD8;
        CUE_Fource_data_off    = 0x553FED0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3172868;
        getCueBall_func_off    = 0x31705A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34289BC;
        GL_width_off    = 0x4F86AA8 + 0x18;
        GL_height_off   = 0x4F86AA8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x54499D0;
        GameRuning_off = 0x55E89E8;
        indexOfObject_func_off    = 0x361ACCC;
        count_func_off    = 0x361A410;
        objectAtIndex_func_off    = 0x361A420;
        inited = true;
    }
    else if(memcmp(pCode, ByteCode18, sizeof(ByteCode18)) == 0 && (strstr(handleandroid->soname,"-2332.so")))
    {
        GameManager_add_offs = 0x53C52D0 ;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36ADDB0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36B0724);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x3329434;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x3329C74;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x3329C74;
        //GetKeyOff_call 0x35881fc
        key_off    = 0x4588FFF;
        //j_getyph 0x341d000
        //getyph   = 0x381D304;
        proportion_off    = 0x5745338;
        //str_datBase 0x4eebac8
        class_str_data_off = 0x4EEBB98;
        isKindOfClass_str_data_off = 0x4EEBC18;
        CUE_Fource_data_off    = 0x5633260;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x320CF48;
        getCueBall_func_off    = 0x320AC80;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x34CC5F8;
        GL_width_off    = 0x50679D8 + 0x18;
        GL_height_off   = 0x50679D8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x55386C0;
        GameRuning_off = 0x56DD0E8;
        indexOfObject_func_off    = 0x36BE660;
        count_func_off    = 0x36BDDAC;
        objectAtIndex_func_off    = 0x36BDDBC;
        inited = true;
    }else if(memcmp(pCode, ByteCode19, sizeof(ByteCode19)) == 0 && (strstr(handleandroid->soname,"-2333.so")))
    {
        GameManager_add_offs = 0x53C4300;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36AD908);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36B0278);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x3329014;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x3329854;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x3329854;
//GetKeyOff_call 0x3587db4
        key_off    = 0x4587FFF;
//j_getyph 0x341cb4c
//getyph   = 0x381CE3C;
        proportion_off    = 0x5744378;
//str_datBase 0x4eeaaf8
        class_str_data_off = 0x4EEABE8;
        isKindOfClass_str_data_off = 0x4EEAC48;
        CUE_Fource_data_off    = 0x56322A0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x320CD28;
        getCueBall_func_off    = 0x320AA60;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34CC19C;
        GL_width_off    = 0x5066A08 + 0x18;
        GL_height_off   = 0x5066A08 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5537700;
        GameRuning_off = 0x56DC128;
        indexOfObject_func_off    = 0x36BE180;
        count_func_off    = 0x36BD8C4;
        objectAtIndex_func_off    = 0x36BD8D4;
        inited = true;
    }
    else if(memcmp(pCode, ByteCode20, sizeof(ByteCode20)) == 0 && (strstr(handleandroid->soname,"-2336.so")))
    {
        GameManager_add_offs = 0x53C6300;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36AE6FC);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36B1070);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x3329E40;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x332A680;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x332A680;
        //GetKeyOff_call 0x3588bdc
        key_off    = 0x56D43A8;
        //j_getyph 0x341d858
        //getyph   = 0x381DDD8;
        proportion_off    = 0x5746378;
        //str_datBase 0x4eecaf8
        class_str_data_off = 0x4EECC08;
        isKindOfClass_str_data_off = 0x4EECC28;
        CUE_Fource_data_off    = 0x56342A0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x320D99C;
        getCueBall_func_off    = 0x320B6E0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x34CCEF0;
        GL_width_off    = 0x5068A08 + 0x18;
        GL_height_off   = 0x5068A08 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5539700;
        GameRuning_off = 0x56DE128;
        indexOfObject_func_off    = 0x36BEFC8;
        count_func_off    = 0x36BE6FC;
        objectAtIndex_func_off    = 0x36BE70C;

        inited = true;
    } else if(memcmp(pCode, ByteCode21, sizeof(ByteCode21)) == 0 && (strstr(handleandroid->soname,"-2342.so")))
    {

        GameManager_add_offs = 0x53BCAB0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36B3A60);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36B63D0);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x332ED18;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x332F558;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x332F558;
        //GetKeyOff_call 0x358de60
        key_off    = 0x56CD918;
        //j_getyph 0x3422b6c
        //getyph   = 0x381908C;
        proportion_off    = 0x573F8E8;
        //str_datBase 0x4ee2c78
        class_str_data_off = 0x4EE2DE8;
        isKindOfClass_str_data_off = 0x4EE2CA8;
        CUE_Fource_data_off    = 0x562D4B0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3213638;
        getCueBall_func_off    = 0x3211370;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x34D21B4;
        GL_width_off    = 0x505EB88 + 0x18;
        GL_height_off   = 0x505EB88 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5531F50;
        GameRuning_off = 0x56D7698;
        indexOfObject_func_off    = 0x36C42F0;
        count_func_off    = 0x36C3A24;
        objectAtIndex_func_off    = 0x36C3A34;

        inited = true;
    } else if(memcmp(pCode, ByteCode22, sizeof(ByteCode22)) == 0 && (strstr(handleandroid->soname,"-2352.so")))
    {
        GameManager_add_offs = 0x5436C30;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3708F68);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x370B8D8);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x3383CF0;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x3384530;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x3384530;
        //GetKeyOff_call 0x35e345c
        key_off    = 0x574CF58;
        //j_getyph 0x3478844
        //getyph   = 0x386E574;
        proportion_off    = 0x57BEF28;
        //str_datBase 0x4f5b6b8
        class_str_data_off = 0x4F5B738;
        isKindOfClass_str_data_off = 0x4F5B6F8;
        CUE_Fource_data_off    = 0x56AC3C0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x326B4BC;
        getCueBall_func_off    = 0x32691F4;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35277B0;
        GL_width_off    = 0x50D8B08 + 0x18;
        GL_height_off   = 0x50D8B08 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x55AF980;
        GameRuning_off = 0x5756CD8;
        indexOfObject_func_off    = 0x37197EC;
        count_func_off    = 0x3718F20;
        objectAtIndex_func_off    = 0x3718F30;

        inited = true;
    } else if(memcmp(pCode, ByteCode23, sizeof(ByteCode23)) == 0 && (strstr(handleandroid->soname,"-2369.so")))
    {

        GameManager_add_offs = 0x544EF28;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x371995C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x371C2D0);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x339474C;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x3394F8C;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x3394F8C;
        //GetKeyOff_call 0x35f3de4
        key_off    = 0x5767538;
        //j_getyph 0x3489174
        //getyph   = 0x387F148;
        proportion_off    = 0x57D9508;
        //str_datBase 0x4f74d38
        class_str_data_off = 0x4F74E78;
        isKindOfClass_str_data_off = 0x4F74DB8;
        CUE_Fource_data_off    = 0x56C69A0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3279DD0;
        getCueBall_func_off    = 0x3277B08;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35381A0;
        GL_width_off    = 0x50F2218 + 0x18;
        GL_height_off   = 0x50F2218 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x55C9710;
        GameRuning_off = 0x57712B8;
        indexOfObject_func_off    = 0x372A200;
        count_func_off    = 0x3729934;
        objectAtIndex_func_off    = 0x3729944;

        inited = true;
    } else if(memcmp(pCode, ByteCode24, sizeof(ByteCode24)) == 0 && (strstr(handleandroid->soname,"-2370.so")))
    {
        GameManager_add_offs = 0x53BDAB0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36B3FC4);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36B6934);
        mVisualCue_off    = 0x440;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x332F198;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x332F9D8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x332F9D8;
        //GetKeyOff_call 0x358e46c
        key_off    = 0x56CE918;
        //j_getyph 0x34230e4
        //getyph   = 0x3819610;
        proportion_off    = 0x57408E8;
        //str_datBase 0x4ee3c78
        class_str_data_off = 0x4EE3CD8;
        isKindOfClass_str_data_off = 0x4EE3C98;
        CUE_Fource_data_off    = 0x562E4B0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3213AF4;
        getCueBall_func_off    = 0x321182C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x34D2710;
        GL_width_off    = 0x505FB88 + 0x18;
        GL_height_off   = 0x505FB88 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5532F50;
        GameRuning_off = 0x56D8698;
        indexOfObject_func_off    = 0x36C4830;
        count_func_off    = 0x36C3F74;
        objectAtIndex_func_off    = 0x36C3F84;

        inited = true;
    } else if(memcmp(pCode, ByteCode25, sizeof(ByteCode25)) == 0 && (strstr(handleandroid->soname,"-2384.so"))) {

        GameManager_add_offs = 0x5541F88;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37B5F88);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37B88FC);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x342B404;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x342BFD4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x342BFD4;
        //GetKeyOff_call 0x342c514
        key_off    = 0x505E7A8;
        //j_getyph 0x37b88fc
        //getyph   = 0x95;
        proportion_off    = 0x46B1C80;
        //str_datBase 0x505e7a8
        class_str_data_off = 0x505E898;
        isKindOfClass_str_data_off = 0x505E7C8;
        CUE_Fource_data_off    = 0x57C4D50;
        CueBall_mov_line_off = 0xA8;
        BallALinePos_off  = 0xC8;
        BallBLinePos_off  = 0xE8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x330A374;
        getCueBall_func_off    = 0x33080AC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35D45FC;
        GL_width_off    = 0x51E2158 + 0x18;
        GL_height_off   = 0x51E2158 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x56BF290;
        GameRuning_off = 0x58718C8;
        indexOfObject_func_off    = 0x37C6824;
        count_func_off    = 0x37C5F58;
        objectAtIndex_func_off    = 0x37C5F68;

        inited = true;
    } else if(memcmp(pCode, ByteCode26, sizeof(ByteCode26)) == 0 && (strstr(handleandroid->soname,"-2393.so"))) {

        GameManager_add_offs = 0x55581C8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37C56B8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37C802C);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x343A700;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x343B354;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x343B354;
        //GetKeyOff_call 0x343b858
        key_off    = 0x50742D8;
        //j_getyph 0x37c802c
        //getyph   = 0x95;
        proportion_off    = 0x46C3C20;
        //str_datBase 0x50742d8
        class_str_data_off = 0x5074378;
        isKindOfClass_str_data_off = 0x50743C8;
        CUE_Fource_data_off    = 0x57DBC80;
        CueBall_mov_line_off = 0xB0; //
        BallALinePos_off  = 0xD0; //
        BallBLinePos_off  = 0xF0; //
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3319290;
        getCueBall_func_off    = 0x331695C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35E3CC0;
        GL_width_off    = 0x51F7CA8 + 0x18;
        GL_height_off   = 0x51F7CA8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x56D61C0;
        GameRuning_off = 0x58887F8;
        indexOfObject_func_off    = 0x37D5F88;
        count_func_off    = 0x37D56BC;
        objectAtIndex_func_off    = 0x37D56CC;

        inited = true;
    } else if(memcmp(pCode, ByteCode27, sizeof(ByteCode27)) == 0 && (strstr(handleandroid->soname,"-2392.so"))) {

        GameManager_add_offs = 0x55571C8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37C47E8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37C7158);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x3439918;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x343A56C;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x343A56C;
        //GetKeyOff_call 0x343aa70
        key_off    = 0x50732D8;
        //j_getyph 0x37c7158
        //getyph   = 0x95;
        proportion_off    = 0x46C2C20;
        //str_datBase 0x50732d8
        class_str_data_off = 0x5073378;
        isKindOfClass_str_data_off = 0x5073408;
        CUE_Fource_data_off    = 0x57DAC80;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3318558;
        getCueBall_func_off    = 0x3315C24;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35E2E28;
        GL_width_off    = 0x51F6CA8 + 0x18;
        GL_height_off   = 0x51F6CA8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x56D51C0;
        GameRuning_off = 0x58877F8;
        indexOfObject_func_off    = 0x37D5080;
        count_func_off    = 0x37D47C4;
        objectAtIndex_func_off    = 0x37D47D4;

        inited = true;
    } else if(memcmp(pCode, ByteCode28, sizeof(ByteCode28)) == 0 && (strstr(handleandroid->soname,"-2391.so"))) {

        GameManager_add_offs = 0x55571D8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37C51D8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37C7B4C);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x343A180;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x343ADD4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x343ADD4;
        //GetKeyOff_call 0x343b2d8
        key_off    = 0x50732E8;
        //j_getyph 0x37c7b4c
        //getyph   = 0x95;
        proportion_off    = 0x46C2C20;
        //str_datBase 0x50732e8
        class_str_data_off = 0x5073338;
        isKindOfClass_str_data_off = 0x50733A8;
        CUE_Fource_data_off    = 0x57DAC90;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3318CAC;
        getCueBall_func_off    = 0x3316378;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35E3814;
        GL_width_off    = 0x51F6CB8 + 0x18;
        GL_height_off   = 0x51F6CB8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x56D51D0;
        GameRuning_off = 0x5887808;
        indexOfObject_func_off    = 0x37D5A80;
        count_func_off    = 0x37D51B4;
        objectAtIndex_func_off    = 0x37D51C4;

        inited = true;
    } else if(memcmp(pCode, ByteCode29, sizeof(ByteCode29)) == 0 && (strstr(handleandroid->soname,"-2388.so"))) {

        GameManager_add_offs = 0x5541FB8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37B64D0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37B8E40);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x342B644;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x342C218;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x342C218;
        //GetKeyOff_call 0x342c754
        key_off    = 0x505E7A8;
        //j_getyph 0x37b8e40
        //getyph   = 0x95;
        proportion_off    = 0x46B1C60;
        //str_datBase 0x505e7a8
        class_str_data_off = 0x505E868;
        isKindOfClass_str_data_off = 0x505E8B8;
        CUE_Fource_data_off    = 0x57C4D80;
        CueBall_mov_line_off = 0xA8;
        BallALinePos_off  = 0xC8;
        BallBLinePos_off  = 0xE8;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x330A764;
        getCueBall_func_off    = 0x330849C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x35D4AF4;
        GL_width_off    = 0x51E2158 + 0x18;
        GL_height_off   = 0x51E2158 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x56BF2C0;
        GameRuning_off = 0x58718F8;
        indexOfObject_func_off    = 0x37C6D54;
        count_func_off    = 0x37C6488;
        objectAtIndex_func_off    = 0x37C6498;

        inited = true;
    } else if(memcmp(pCode, ByteCode30, sizeof(ByteCode30)) == 0 && (strstr(handleandroid->soname,"-2396.so"))) {

        GameManager_add_offs = 0x5589018;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37E879C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37EB10C);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x345BA80;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x345C6D4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x345C6D4;
        //GetKeyOff_call 0x345cbe0
        key_off    = 0x50A4C18;
        //j_getyph 0x37eb10c
        //getyph   = 0x95;
        proportion_off    = 0x46EBBB0;
        //str_datBase 0x50a4c18
        class_str_data_off = 0x50A4D08;
        isKindOfClass_str_data_off = 0x50A4C68;
        CUE_Fource_data_off    = 0x580F3C0;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3339FE0;
        getCueBall_func_off    = 0x33376AC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x3606D88;
        GL_width_off    = 0x5228998 + 0x18;
        GL_height_off   = 0x5228998 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5709190;
        GameRuning_off = 0x58BBFB8;
        indexOfObject_func_off    = 0x37F8FF4;
        count_func_off    = 0x37F8728;
        objectAtIndex_func_off    = 0x37F8738;

        inited = true;
    } else if(memcmp(pCode, ByteCode31, sizeof(ByteCode31)) == 0 && (strstr(handleandroid->soname,"-2400.so"))) {

        GameManager_add_offs = 0x55859B8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x37E5DD8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x37E8748);
        mVisualCue_off    = 0x468;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x3458B94;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x34597E8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x34597E8;
        //GetKeyOff_call 0x3459cf4
        key_off    = 0x50A1998;
        //j_getyph 0x37e8748
        //getyph   = 0x95;
        proportion_off    = 0x46E9BB0;
        //str_datBase 0x50a1998
        class_str_data_off = 0x50A1A08;
        isKindOfClass_str_data_off = 0x50A1A78;
        CUE_Fource_data_off    = 0x580BE10;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4E0;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x3336DCC;
        getCueBall_func_off    = 0x3334498;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x3604128;
        GL_width_off    = 0x5225838 + 0x18;
        GL_height_off   = 0x5225838 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5705BE0;
        GameRuning_off = 0x58B8B38;
        indexOfObject_func_off    = 0x37F663C;
        count_func_off    = 0x37F5D70;
        objectAtIndex_func_off    = 0x37F5D80;

        inited = true;
    } else if(memcmp(pCode, ByteCode32, sizeof(ByteCode32)) == 0 && (strstr(handleandroid->soname,"-2407.so"))) {

        GameRuning_off = 0x592B568;
        GameManager_add_offs = 0x55EF0B8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3821A84);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x38243F4);
        mVisualCue_off    = 0x488;
        visualGuide_off    = 0x3F8;
        //Update_visualGuide    = 0x3460788;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x34613DC;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x34613DC;
        //GetKeyOff_call 0x34618e8
        key_off    = 0x510A468;
        //j_getyph 0x38243f4
        //getyph   = 0x95;
        proportion_off    = 0x47383A0;
        //str_datBase 0x510a468
        class_str_data_off = 0x510A498;
        isKindOfClass_str_data_off = 0x510A4C8;
        CUE_Fource_data_off    = 0x587DC10;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        //pData2 0x34618ec
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4D8;
        Table_Balls_off    = 0x438;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x3334178; //
        getCueBall_func_off = 0x3331C04; //
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x3650E3C;
        GL_width_off    = 0x528F838 + 0x18;
        GL_height_off   = 0x528F838 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5771390;
        GameRuning_off = 0x592B568;
        indexOfObject_func_off    = 0x3832328;
        count_func_off    = 0x3831A5C;
        objectAtIndex_func_off    = 0x3831A6C;

        inited = true;
    } else if(memcmp(pCode, ByteCode33, sizeof(ByteCode33)) == 0 && (strstr(handleandroid->soname,
                                                                           "-2413.so"))) {

        GameManager_add_offs = 0x53ABF78;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3692578);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3694EE8);
        mVisualCue_off    = 0x488;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x32CE88C;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x32CF4D4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x32CF4D4;
//GetKeyOff_call 0x32cf9e0
        key_off    = 0x4ED2198;
//j_getyph 0x3694ee8
//getyph   = 0x95;
        proportion_off    = 0x45852E0;
//str_datBase 0x4ed2198
        class_str_data_off = 0x4ED22E8;
        isKindOfClass_str_data_off = 0x4ED2258;
        CUE_Fource_data_off    = 0x562D010;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;//0xd0 =  CueBall_mov_line_off+0x20
        BallBLinePos_off  = 0xF0;//0xf0 = BallALinePos_off+0x20
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4D8;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34C1984;
        GL_width_off    = 0x5051B18 + 0x18;
        GL_height_off   = 0x5051B18 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5525070;
        GameRuning_off = 0x56D97E8;
        indexOfObject_func_off    = 0x36A2E4C;
        count_func_off    = 0x36A2580;
        objectAtIndex_func_off    = 0x36A2590;


////修正
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x31A2754;
        getCueBall_func_off = 0x31A01DC;
        inited = true;
    }
    else if(memcmp(pCode, ByteCode34, sizeof(ByteCode34)) == 0 && (strstr(handleandroid->soname,
                                                                          "-2419.so"))) {
        GameManager_add_offs = 0x53AD078;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3692C10);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3695580);
        mVisualCue_off    = 0x488;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x32CEDAC;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x32CF9F8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x32CF9F8;
//GetKeyOff_call 0x32cff04
        key_off    = 0x4ED3298;
//j_getyph 0x3695580
//getyph   = 0x95;
        proportion_off    = 0x4586308;
//str_datBase 0x4ed3298
        class_str_data_off = 0x4ED3388;
        isKindOfClass_str_data_off = 0x4ED32E8;
        CUE_Fource_data_off    = 0x562E110;
        CueBall_mov_line_off = 0xB0;

        BallALinePos_off  = 0xD0;//0xd0 =  CueBall_mov_line_off+0x20
        BallBLinePos_off  = 0xF0;//0xf0 = BallALinePos_off+0x20

        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4D8;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34C1F54;
        GL_width_off    = 0x5052C18 + 0x18;
        GL_height_off   = 0x5052C18 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5526170;
        GameRuning_off = 0x56DA8E8;
        indexOfObject_func_off    = 0x36A348C;
        count_func_off    = 0x36A2BD8;
        objectAtIndex_func_off    = 0x36A2BE8;

////修正
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x31A27F0;
        getCueBall_func_off = 0x31A0278;

        inited = true;
    } else if(memcmp(pCode, ByteCode35, sizeof(ByteCode35)) == 0 && (strstr(handleandroid->soname,
                                                                            "-2421.so"))) {
        GameManager_add_offs = 0x53AB078;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3693094);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3695A08);
        mVisualCue_off    = 0x488;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x32CF3A4;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x32CFFF8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x32CFFF8;
//GetKeyOff_call 0x32d0504
        key_off    = 0x4ED1298;
//j_getyph 0x3695a08
//getyph   = 0x95;
        proportion_off    = 0x45852D0;
//str_datBase 0x4ed1298
        class_str_data_off = 0x4ED13F8;
        isKindOfClass_str_data_off = 0x4ED13E8;
        CUE_Fource_data_off    = 0x562C110;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4D8;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34C24B0;
        GL_width_off    = 0x5050C18 + 0x18;
        GL_height_off   = 0x5050C18 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x5524170;
        GameRuning_off = 0x56D88E8;
        indexOfObject_func_off    = 0x36A3948;
        count_func_off    = 0x36A307C;
        objectAtIndex_func_off    = 0x36A308C;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x31A2D60;
        getCueBall_func_off =  0x31A07E8;

        inited = true;
    } else if(memcmp(pCode, ByteCode36, sizeof(ByteCode36)) == 0 && (strstr(handleandroid->soname,
                                                                            "-2427.so"))) {
        GameManager_add_offs = 0x53F57B8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36BBA28);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36BE39C);
        mVisualCue_off    = 0x488;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x32F7BA0;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x32F87F4;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x32F87F4;
//GetKeyOff_call 0x32f8d00
        key_off    = 0x4F1B618;
//j_getyph 0x36be39c
//getyph   = 0x95;
        proportion_off = 0x45C2210;
//str_datBase 0x4f1b618
        class_str_data_off = 0x4F1B6C8;
        isKindOfClass_str_data_off = 0x4F1B788;
        CUE_Fource_data_off    = 0x5679FE0;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4D8;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34EAD70;
        GL_width_off    = 0x509AF98 + 0x18;
        GL_height_off   = 0x509AF98 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x556F520;
        GameRuning_off = 0x57267A8;
        indexOfObject_func_off    = 0x36CC324;
        count_func_off    = 0x36CBA58;
        objectAtIndex_func_off    = 0x36CBA68;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x31CAE9C;
        getCueBall_func_off =  0x31C8924;

        inited = true;
    } else if(memcmp(pCode, ByteCode37, sizeof(ByteCode37)) == 0 && (strstr(handleandroid->soname,
                                                                            "-2445.so"))) {
        GameManager_add_offs = 0x4CF2558;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3175384);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3177CF8);
        mVisualCue_off    = 0x3A0;
        visualGuide_off    = 0x318;
//Update_visualGuide    = 0x2DD9620;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x2DD9E18;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x2DD9E18;
//GetKeyOff_call 0x2dda32c
        key_off    = 0x4F50450;
//j_getyph 0x3177cf8
//getyph   = 0x95;
        proportion_off    = 0x4FA68B8;
//str_datBase 0x4913600
        class_str_data_off = 0x4913690;
        isKindOfClass_str_data_off = 0x4913660;
        CUE_Fource_data_off    = 0x4EF9640;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x3A8;
        Table_visualTableOrigin_off    = 0x3F0;
        Table_Balls_off    = 0x350;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x2FB41BC;
        GL_width_off    = 0x4A31B98 + 0x18;
        GL_height_off   = 0x4A31B98 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4E34C98;
        GameRuning_off = 0x4F59D20;
        indexOfObject_func_off    = 0x3185BD8;
        count_func_off    = 0x318530C;
        objectAtIndex_func_off    = 0x318531C;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2CABC7C;
        getCueBall_func_off =  0x2CA9704;

        inited = true;
    }else if(memcmp(pCode, ByteCode38, sizeof(ByteCode38)) == 0 && (strstr(handleandroid->soname,
                                                                           "-2448.so"))){
        GameManager_add_offs = 0x4CF3598;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3175C78);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x31785E8);
        mVisualCue_off    = 0x3A0;
        visualGuide_off    = 0x318;
        //Update_visualGuide    = 0x2DD99D0;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
        //update_visualGuide    = 0x2DDA1C8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
        //update_visualGuide    = 0x2DDA1C8;
        //GetKeyOff_call 0x2dda6dc
        key_off    = 0x4F51490;
        //j_getyph 0x31785e8
        //getyph   = 0x95;
        proportion_off    = 0x4FA78F8;
        //str_datBase 0x49145c0
        class_str_data_off = 0x4914650;
        isKindOfClass_str_data_off = 0x4914610;
        CUE_Fource_data_off    = 0x4EFA680;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;
        BallBLinePos_off  = 0xF0;
        Table_tableBounds_off    = 0x3A8;
        Table_visualTableOrigin_off    = 0x3F0;
        Table_Balls_off    = 0x350;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x2FB49DC;
        GL_width_off    = 0x4A32BF8 + 0x18;
        GL_height_off   = 0x4A32BF8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4E35CD8;
        GameRuning_off = 0x4F5AD60;
        indexOfObject_func_off    = 0x3186500;
        count_func_off    = 0x3185C34;
        objectAtIndex_func_off    = 0x3185C44;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2CABE0C;
        getCueBall_func_off = 0x2CA9894;

        inited = true;

    }else if(memcmp(pCode, ByteCode39, sizeof(ByteCode39)) == 0 && (strstr(handleandroid->soname,
                                                                           "-2451.so"))){
        GameManager_add_offs = 0x53F57B8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x36BBDE0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x36BE750);
        mVisualCue_off    = 0x488;
        visualGuide_off    = 0x3F8;
//Update_visualGuide    = 0x32F8048;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x32F8C98;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x32F8C98;
//GetKeyOff_call 0x32f91a4
        key_off    = 0x571CA28;
//j_getyph 0x36be750
//getyph   = 0x95;
        proportion_off    = 0x578A898;
//str_datBase 0x4f1b618
        class_str_data_off = 0x4F1B708;
        isKindOfClass_str_data_off = 0x4F1B748;
        CUE_Fource_data_off    = 0x5679FE0;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;  ///
        BallBLinePos_off  = 0xF0;  ///
        Table_tableBounds_off    = 0x490;
        Table_visualTableOrigin_off    = 0x4D8;
        Table_Balls_off    = 0x438;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x34EB0FC;
        GL_width_off    = 0x509AF98 + 0x18;
        GL_height_off   = 0x509AF98 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x556F520;
        GameRuning_off = 0x57267A8;
        indexOfObject_func_off    = 0x36CC6B0;
        count_func_off    = 0x36CBDE4;
        objectAtIndex_func_off    = 0x36CBDF4;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x31CB3F8;
        getCueBall_func_off = 0x31C8E80;

        inited = true;
    } else if(memcmp(pCode, ByteCode40, sizeof(ByteCode40)) == 0 && (strstr(handleandroid->soname,
                                                                           "-2477.so"))){
        GameManager_add_offs = 0x4B84018;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x30195D4);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x301BF48);
        mVisualCue_off    = 0x3F0;  ///
        visualGuide_off    = 0x368; ///
//Update_visualGuide    = 0x2C7E238;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x2C7EA30;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x2C7EA30;
//GetKeyOff_call 0x2c7ef44
        key_off    = 0x47B37B0;
//j_getyph 0x301bf48
//getyph   = 0x95;
        proportion_off    = 0x3F97A90;
//str_datBase 0x47b37b0
        class_str_data_off = 0x47B37E0;
        isKindOfClass_str_data_off = 0x47B37F0;
        CUE_Fource_data_off    = 0x4D194B0;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;///
        BallBLinePos_off  = 0xF0;///
        Table_tableBounds_off    = 0x3F8; ///
        Table_visualTableOrigin_off    = 0x440; ///
        Table_Balls_off    = 0x3A0;  ////
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x2E587E4;
        GL_width_off    = 0x48D2D88 + 0x18;
        GL_height_off   = 0x48D2D88 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4C726A8;
        GameRuning_off = 0x4D73C60;
        indexOfObject_func_off    = 0x3029E6C;
        count_func_off    = 0x30295A0;
        objectAtIndex_func_off    = 0x30295B0;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2B4FF20;
        getCueBall_func_off = 0x2B4D9B0;

        inited = true;
    }  else if(memcmp(pCode, ByteCode41, sizeof(ByteCode41)) == 0 && (strstr(handleandroid->soname,
                                                                             "-2491.so"))){
        GameManager_add_offs = 0x4B6F1D8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3016230);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3018BA4);
        mVisualCue_off    = 0x3F0;  ///
        visualGuide_off    = 0x368; ///
//Update_visualGuide    = 0x2C7E238;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x2C7EA30;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x2C7EA30;
//GetKeyOff_call 0x2c7ef44
        key_off    = 0x4D55590;
//j_getyph 0x301bf48
//getyph   = 0x95;
        proportion_off    = 0x4DAB9F8;
//str_datBase 0x47b37b0
        class_str_data_off = 0x479EDA0;
        isKindOfClass_str_data_off = 0x479ED90;
        CUE_Fource_data_off    = 0x4D046A0;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;///
        BallBLinePos_off  = 0xF0;///
        Table_tableBounds_off    = 0x3F8; ///
        Table_visualTableOrigin_off    = 0x440; ///
        Table_Balls_off    = 0x3A0;  ////
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x2E587E4;
        GL_width_off    = 0x48BE1B8 + 0x18;
        GL_height_off   = 0x48BE1B8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4C5D868;
        GameRuning_off = 0x4D5EE60;
        indexOfObject_func_off    = 0x3026ACC;
        count_func_off    = 0x3026200;
        objectAtIndex_func_off    = 0x3026210;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2B4CA44;
        getCueBall_func_off = 0x2B4A4CC;

        inited = true;
    } else if(memcmp(pCode, ByteCode42, sizeof(ByteCode42)) == 0 && (strstr(handleandroid->soname,
                                                                           "-2499.so"))){
        GameManager_add_offs = 0x4B7F1D8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x3016304);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3018C78);
        mVisualCue_off    = 0x3F0;  ///
        visualGuide_off    = 0x368; ///
//Update_visualGuide    = 0x2C7E238;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;
//update_visualGuide    = 0x2C7EA30;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x2C7EA30;
//GetKeyOff_call 0x2c7ef44
        key_off    = 0x4D65590;
//j_getyph 0x301bf48
//getyph   = 0x95;
        proportion_off    = 0x4DBB9F8;
//str_datBase 0x47b37b0
        class_str_data_off = 0x47AED90;
        isKindOfClass_str_data_off = 0x47AED60;
        CUE_Fource_data_off    = 0x4D146A0;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;///
        BallBLinePos_off  = 0xF0;///
        Table_tableBounds_off    = 0x3F8; ///
        Table_visualTableOrigin_off    = 0x440; ///
        Table_Balls_off    = 0x3A0;  ////
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;
//virtualSize    = 0x2E587E4;
        GL_width_off    = 0x48CE1B8 + 0x18;
        GL_height_off   = 0x48CE1B8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4C6D868;
        GameRuning_off = 0x4D6EE60;
        indexOfObject_func_off    = 0x3026BA4;
        count_func_off    = 0x30262D8;
        objectAtIndex_func_off    = 0x30262E8;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2B4CD1C;
        getCueBall_func_off = 0x2B4A7A4;

        inited = true;
    } else if(memcmp(pCode, ByteCode43, sizeof(ByteCode43)) == 0 && (strstr(handleandroid->soname,
                                                                           "-2555.so"))){

        GameManager_add_offs = 0x4C2C1C8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x30868E8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x3089258);
        mVisualCue_off    = 0x3F0;  ///
        visualGuide_off    = 0x368; ///
//Update_visualGuide    = 0x2C7E238;
        isNoMoving_off    = 0x30;
        aimAngle_off    = 0x28;

//update_visualGuide    = 0x2C7EA30;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x8;
        isKindOfClass_off    = 0x32;
        visualGuide_currtype_off    = 0x20;
//update_visualGuide    = 0x2C7EA30;
//GetKeyOff_call 0x2c7ef44
        key_off    = 0x4E19070;
//j_getyph 0x301bf48
//getyph   = 0x95;
        proportion_off    = 0x4E6F4D8;

//str_datBase 0x47b37b0
        class_str_data_off = 0x48587D0;
        isKindOfClass_str_data_off = 0x4858930;
        CUE_Fource_data_off    = 0x4DC7380;
        CueBall_mov_line_off = 0xB0;
        BallALinePos_off  = 0xD0;///
        BallBLinePos_off  = 0xF0;///

        Table_tableBounds_off    = 0x3F8; ///
        Table_visualTableOrigin_off    = 0x440; ///
        Table_Balls_off    = 0x3A0;  ////
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x98;
        Ball_State    = 0x9C;
        BallBallCollision_ballB_off    = 0x20;
        Collision_time_off    = 0x8;

//virtualSize    = 0x2E587E4;
        GL_width_off    = 0x497BBB8 + 0x18;
        GL_height_off   = 0x497BBB8 + 0x20;
        CUE_PROPERTIES_ACCURACY_data_off = 0x4D1EDF8;
        GameRuning_off = 0x4E22940;
        indexOfObject_func_off    = 0x309714C;
        count_func_off    = 0x3096880;
        objectAtIndex_func_off    = 0x3096890;

        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2BB3940;
        getCueBall_func_off = 0x2BB13C8;

        inited = true;
    }
#else
    pCode = (unsigned char *) (handleandroid->base + 0x1612660);
    unsigned char ByteCode[16] = {0x94, 0x03, 0x9F, 0xE5, 0x00, 0x00, 0x8F, 0xE0, 0x74, 0xF8, 0x1C,
                                  0xEB, 0x00, 0x40, 0xA0, 0xE1};//4.5.2
    unsigned char ByteCode1[16] = {0x35, 0xFF, 0x2F, 0xE1, 0xB4, 0x06, 0x9F, 0xE5, 0xE0, 0x70, 0x84,
                                   0xE2, 0xB8, 0x62, 0x9A, 0xE5};//4.6.0
    unsigned char ByteCode2[16] = {0x3F, 0x34, 0xA0, 0xE3, 0x37, 0xFF, 0x2F, 0xE1, 0x00, 0x00, 0x00,
                                   0xE3, 0x20, 0x01, 0x44, 0xE3};//4.6.1
   ///以上版本已经强制更新

    unsigned char ByteCode3[16] = {0x38,0x02,0x9F,0xE5,0x00,0x70,0x8F,0xE0,0x06,0x00,0xA0,0xE1,0x07,0x10,0xA0,0xE1};//4.6.2 2170 //gx
    unsigned char ByteCode4[16] = {0x32,0xFF,0x2F,0xE1,0x00,0x9A,0xB6,0xEE,0x00,0x0A,0x90,0xED,0x0C,0x1A,0x3B,0xEE};//4.7.5 2182 //gx
    unsigned char ByteCode5[16]  ={0xDB,0x79,0x28,0xEB,0x3C,0x50,0x9D,0xE5,0x00,0x40,0xA0,0xE1,0x05,0x10,0xA0,0xE1};//4.7.7 2188 //gx ---

    unsigned char ByteCode6[16]  ={0x0E,0x00,0x80,0xE8,0x03,0x00,0x00,0xEA,0x40,0x10,0x9D,0xE5,0x3C,0x20,0x9D,0xE5};//4.8.0 2201 //gx  //强制更新了
    unsigned char ByteCode7[16]  ={0x00,0x00,0x95,0xE5,0x64,0x70,0x90,0xE5,0xF0,0x01,0x9F,0xE5,0x00,0x00,0x8F,0xE0};//4.8.1 2216 //gx  //强制更新了

    unsigned char ByteCode8[16]  ={0x01,0x00,0x56,0xE3,0x54,0x00,0x00,0x1A,0xE4,0x62,0x99,0xE5,0xF4,0x52,0x99,0xE5};//4.8.2 2221  //gx --
    unsigned char ByteCode9[16]  ={0x15,0x1E,0x80,0xE2,0x06,0x00,0xA0,0xE1,0x33,0xFF,0x2F,0xE1,0x0C,0x00,0x8D,0xE2};//4.8.3 2223  //gx --
    unsigned char ByteCode10[16]  ={0x00,0x50,0x9A,0xE5,0x01,0x60,0xA0,0xE1,0x08,0x00,0x9A,0xE5,0x06,0x10,0x48,0xE0};//4.8.4 2224 //gx
    unsigned char ByteCode11[16]  ={0x18,0x00,0xD4,0xE5,0x01,0x00,0x10,0xE3,0x01,0x00,0x00,0x0A,0x20,0x00,0x94,0xE5};//4.8.5 2238 //gx --
    unsigned char ByteCode12[16]  ={0x07,0x10,0xA0,0xE1,0xFA,0xA9,0x2A,0xEB,0x00,0x20,0xA0,0xE1,0x06,0x00,0xA0,0xE1};//4.9.0 2246 //gx --
    unsigned char ByteCode13[16]  ={0x04,0x20,0x9D,0xE5,0x01,0x50,0x13,0xE2,0xD3,0x60,0xE6,0xE7,0xA1,0x20,0xA0,0x01};//4.9.0 2264 //gx --
    unsigned char ByteCode14[16]  ={0x14,0x00,0x8D,0xE5,0x10,0x00,0x8D,0xE5,0x04,0x00,0xA0,0xE1,0x90,0xDC,0xD4,0xEB};//4.9.1 2273 //gx
    unsigned char ByteCode15[16]  ={0x06,0x10,0xA0,0xE1,0x7C,0x6C,0x2C,0xEB,0x00,0x70,0xA0,0xE1,0x76,0x0F,0x8A,0xE2};//5.0.0 2296 //gx
    unsigned char ByteCode16[16]  ={0x0C,0x20,0x9D,0xE5,0x01,0x10,0x9F,0xE7,0x00,0x10,0x91,0xE5,0x02,0x10,0x51,0xE0};//5.0.1 2299 //gx
    unsigned char ByteCode17[16]  ={0x4C,0x00,0x4B,0xE2,0xFE,0xE7,0xF5,0xEB,0x38,0x00,0x4B,0xE2,0xFC,0xE7,0xF5,0xEB};//5.1.0 2309 //gx
    unsigned char ByteCode18[16]  ={0x14,0x60,0x9D,0xE5,0x05,0x10,0xA0,0xE1,0x06,0x00,0xA0,0xE1,0xB2,0x25,0x2F,0xEB};//5.2.0 2332 //gx
    unsigned char ByteCode19[16]  ={0x14,0x70,0x9D,0xE5,0x00,0x60,0xA0,0xE1,0xD8,0x05,0x00,0xE3,0x00,0x50,0x89,0xE0};//5.2.1 2333 //gx

    unsigned char ByteCode20[16]  ={0x06,0x20,0xA0,0xE1,0xFE,0x35,0xA0,0xE3,0x3C,0xFF,0x2F,0xE1,0x24,0x43,0x97,0xE5,};//5.2.2 2336
    unsigned char ByteCode21[16]  ={0x02,0x02,0x8D,0xE8,0x06,0x10,0xA0,0xE1,0x08,0x00,0x8D,0xE5,0x04,0x00,0xA0,0xE1}; //5.2.3 (2342)
    unsigned char ByteCode22[16]  ={0x48,0x60,0x8D,0xE5,0x0A,0x10,0xA0,0xE1,0xCF,0x9E,0xF7,0xEB,0x14,0x60,0x90,0xE5,};//5.2.5 2369
    unsigned char ByteCode23[16]  ={0x00,0x40,0xA0,0xE1,0xDC,0x42,0x89,0xE5,0x05,0x10,0xA0,0xE1,0x3C,0x4E,0x2F,0xEB,};//5.2.6 2370
    unsigned char ByteCode24[16]  ={0xA2,0x08,0x03,0xE3,0x03,0x10,0xA0,0xE1,0xB2,0x00,0xC1,0xE0,0x0C,0x00,0x95,0xE5,};// 5.3.0 2384
    unsigned char ByteCode25[16]  ={0x04,0x00,0xA0,0xE1,0x06,0x10,0xA0,0xE1,0xAC,0xE2,0x3C,0xEB,0x2C,0x00,0x94,0xE5,};// 5.3.0 2392
    unsigned char ByteCode26[16]  ={0x96,0x00,0x00,0x1A,0x18,0x00,0xD4,0xE5,0x00,0x00,0x50,0xE3,0x93,0x00,0x00,0x0A,};// 5.3.0 2391
    unsigned char ByteCode27[16]  ={0x04,0x00,0xA0,0xE1,0x06,0x10,0xA0,0xE1,0x04,0xE4,0x3C,0xEB,0x2C,0x00,0x94,0xE5,};// 5.3.0 2393
    unsigned char ByteCode28[16]  ={0xAC,0x10,0x94,0xE5,0x00,0x00,0x51,0xE3,0x03,0x00,0x00,0x1A,0x9C,0x0B,0x1F,0xE5,};// 5.3.0 2396
    unsigned char ByteCode29[16]  ={0x2D,0x78,0xFD,0xEB,0x10,0x00,0x94,0xE5,0x08,0x00,0x10,0xE3,0x14,0x00,0x00,0x0A,};// 5.3.1 2400
    unsigned char ByteCode30[16]  ={0x13,0xFA,0xFF,0xEB,0x04,0x00,0xA0,0xE1,0x10,0x8C,0xBD,0xE8,0xAC,0x30,0x8A,0x01,};// 5.4.0 2407
    unsigned char ByteCode31[16]  ={0x1F,0x00,0x00,0x0A,0x05,0x00,0x50,0xE1,0x05,0x00,0x00,0x0A,
                                   0x10,0x10,0x94,0xE5,};//5.4.1 2413
    unsigned char ByteCode32[16]  ={0x0C,0x20,0x91,0xE5,0x05,0x10,0xA0,0xE1,0x32,0xFF,0x2F,0xE1,
                                   0x10,0x00,0x94,0xE5,};//5.4.2 2419
    unsigned char ByteCode33[16]  ={0x14,0x20,0x9F,0xE5,0x02,0x20,0x9F,0xE7,0x08,0x20,0x82,0xE2,
                                   0x00,0x20,0x81,0xE5,};//5.4.3 2421
    unsigned char ByteCode34[16]  ={0x00,0x20,0xA0,0xE1,0x06,0x00,0xA0,0xE1,0x07,0x10,0xA0,0xE1,
                                   0x32,0xFF,0x2F,0xE1,};//5.4.5 2427
    unsigned char ByteCode35[16] = {0x84, 0xF0, 0x7B, 0x01, 0x60, 0xF0, 0x7B, 0x01, 0x14, 0xF0,
                                    0x7B, 0x01, 0xE0, 0x9C, 0x0F, 0x01,};//5.6.1 2555
    if (memcmp(pCode, ByteCode, sizeof(ByteCode)) == 0) {
        GameManager_add_offs = 0x2E71E54;
        mVisualCue_off = 0x2A8;
        visualGuide_off = 0x27C;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off = 0xA0;
        BallBLinePos_off = 0xC0;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;

        visualGuide_Table_off = 0;
        Table_visualTableOrigin_off = 0x318;
        Table_tableBounds_off = 0x2C8;

        key_off = 0x2FE4300;
        proportion_off = 0x301E35C;

        GL_width_off = 0x2CC8E90;
        GL_height_off = 0x2CC8E94;

        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        getCueBall_func_off = 0x18997CC;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x189BF58;
        Collision_time_off = 0x8;
        CUE_PROPERTIES_ACCURACY_data_off = 0x2F3C3F0;
        CUE_Fource_data_off = 0x2F94A28;
        BallBallCollision_ballB_off = 0x1C;
        visualGuide_currtype_off = 0x10;
        Ball_Type = 0x74;

        class_str_data_off = 0x2C046D8;
        isKindOfClass_str_data_off = 0x2C04720;

        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x1D50840);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x1D532BC);

        GameRuning_off = 0x2FE9894;
        inited = true;
    } else if (memcmp(pCode, ByteCode1, sizeof(ByteCode1)) == 0) {
        LOGPOS;
        GameManager_add_offs = 0x307179C;
        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x1E84584);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x1E87000);
        mVisualCue_off = 0x2AC;
        visualGuide_off = 0x280;
//Update_visualGuide    = 0x1ABD88C;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off = 0xA0;
        BallBLinePos_off = 0xC0;
//update_visualGuide    = 0x1ABE228;
        visualGuide_Table_off = 0x0;
        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        visualGuide_currtype_off = 0x10;
//GetKeyOff_call 0x1d4199c
        key_off = 0x31F8BC0;
//j_getyph 0x1bbad84
//getyph   = 0x1FFAD7C;
        proportion_off = 0x3232D14;
//str_datBase 0x2dfb660
        class_str_data_off = 0x2DFB670;
        isKindOfClass_str_data_off = 0x2DFB6C0;
        CUE_Fource_data_off = 0x31A7750;
        Table_tableBounds_off = 0x2D0;
        Table_visualTableOrigin_off = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x19B7728;
        getCueBall_func_off = 0x19B4FAC;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        Ball_Type = 0x74;
        BallBallCollision_ballB_off = 0x1C;
        Collision_time_off = 0x8;
//virtualSize    = 0x1C7CE2C;
        GL_width_off = 0x2EC2E70;
        GL_height_off = 0x2EC2E74;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3141528;
        GameRuning_off = 0x31FE154;
        inited = true;
    } else if (memcmp(pCode, ByteCode2, sizeof(ByteCode2)) == 0) {
        LOGPOS;
        GameManager_add_offs = 0x307179C;
        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x1E84340);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x1E86DBC);
        mVisualCue_off = 0x2AC;
        visualGuide_off = 0x280;
//Update_visualGuide    = 0x1ABD74C;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;
//update_visualGuide    = 0x1ABE0E8;
        visualGuide_Table_off = 0x0;
        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        visualGuide_currtype_off = 0x10;
//GetKeyOff_call 0x1d41708
        key_off = 0x31F8BC0;
//j_getyph 0x1bbaa6c
//getyph   = 0x1FFABF4;
        proportion_off = 0x3232D14;
//str_datBase 0x2dfb660
        class_str_data_off = 0x2DFB678;
        isKindOfClass_str_data_off = 0x2DFB6D0;
        CUE_Fource_data_off = 0x31A7750;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off = 0xA0;
        BallBLinePos_off = 0xC0;
        Table_tableBounds_off = 0x2D0;
        Table_visualTableOrigin_off = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x19B7818;
        getCueBall_func_off = 0x19B50A8;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        Ball_Type = 0x74;
        BallBallCollision_ballB_off = 0x1C;
        Collision_time_off = 0x8;
//virtualSize    = 0x1C7CAEC;
        GL_width_off = 0x2EC2E70;
        GL_height_off = 0x2EC2E74;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3141528;
        GameRuning_off = 0x31FE154;
        inited = true;
    } else if (memcmp(pCode, ByteCode3, sizeof(ByteCode3)) == 0) {
        GameManager_add_offs = 0x30A6A1C;
        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x1E9CCC8);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x1E9F748);
        mVisualCue_off = 0x2AC;
        visualGuide_off = 0x280;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;
        visualGuide_Table_off = 0x0;
        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        visualGuide_currtype_off = 0x10;
        key_off = 0x3230918;
        proportion_off = 0x326AF8C;
        class_str_data_off = 0x2E2FAE8;
        isKindOfClass_str_data_off = 0x2E2FAF0;
        CUE_Fource_data_off = 0x31DF0D0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off = 0xA0;
        BallBLinePos_off = 0xC0;
        Table_tableBounds_off = 0x2D0;
        Table_visualTableOrigin_off = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x19CF9D0;
        getCueBall_func_off = 0x19CD254;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        Ball_Type = 0x74;
        BallBallCollision_ballB_off = 0x1C;
        Collision_time_off = 0x8;
        GL_width_off = 0x2EF7DF0;
        GL_height_off = 0x2EF7DF4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3177FE8;
        GameRuning_off = 0x3235EAC;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x74;
        Ball_State    = 0x78;
        indexOfObject_func_off    = 0x1EADCE4;
        count_func_off    = 0x1EAD488;
        objectAtIndex_func_off    = 0x1EAD498;
        inited = true;
    } else if (memcmp(pCode, ByteCode4, sizeof(ByteCode4)) == 0) {
        GameManager_add_offs = 0x32EE78C;
        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x20300A4);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x2032B20);
        mVisualCue_off = 0x2AC;
        visualGuide_off = 0x280;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;
        visualGuide_Table_off = 0x0;
        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        visualGuide_currtype_off = 0x10;
        key_off = 0x3490A78;
        proportion_off = 0x34CB0FC;
        class_str_data_off = 0x3074828;
        isKindOfClass_str_data_off = 0x3074840;
        CUE_Fource_data_off = 0x343DA60;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off = 0xA0;
        BallBLinePos_off = 0xC0;
        Table_tableBounds_off = 0x2D0;
        Table_visualTableOrigin_off = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1B2B688;
        getCueBall_func_off = 0x1B28F0C;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        Ball_Type = 0x74;
        BallBallCollision_ballB_off = 0x1C;
        Collision_time_off = 0x8;
        GL_width_off = 0x313E990;
        GL_height_off = 0x313E994;
        CUE_PROPERTIES_ACCURACY_data_off = 0x33C50F8;
        GameRuning_off = 0x349600C;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x74;
        Ball_State    = 0x78;
        indexOfObject_func_off    = 0x20410C8;
        count_func_off    = 0x2040874;
        objectAtIndex_func_off    = 0x2040884;
        inited = true;
    }else if (memcmp(pCode, ByteCode5, sizeof(ByteCode5)) == 0) {
        GameManager_add_offs = 0x32EF9AC;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2030DD4);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2033850);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1C5F9D4;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1C60370;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1eee200
        key_off    = 0x3491C00;
//j_getyph 0x1d66b5c
//getyph   = 0x21B8B1C;
        proportion_off    = 0x34CC284;
//str_datBase 0x30759b0
        class_str_data_off = 0x30759D8;
        isKindOfClass_str_data_off = 0x30759B0;
        CUE_Fource_data_off    = 0x343EBE8;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off = 0x2A0;
        indexOfObject_func_off = 0x2041DF8;
        count_func_off = 0x20415A4;
        objectAtIndex_func_off = 0x20415B4;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1B2C3B0;
        getCueBall_func_off    = 0x1B29C2C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x74;
        Ball_State   = 0x78;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1E28C80;
        GL_width_off    = 0x313FBB0;
        GL_height_off    = 0x313FBB4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x33C62A8;
        GameRuning_off = 0x3497194;
        inited = true;
    }else if (memcmp(pCode, ByteCode6, sizeof(ByteCode6)) == 0) {
        GameManager_add_offs = 0x3469E9C;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2138FBC);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x213BA38);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D5981C;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D5A1B8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1ff5968
        key_off    = 0x36171EC;
//j_getyph 0x1e69c04
//getyph   = 0x22CA62C;
        proportion_off    = 0x36519D4;
//str_datBase 0x31e4360
        class_str_data_off = 0x31E43D8;
        isKindOfClass_str_data_off = 0x31E43A0;
        CUE_Fource_data_off    = 0x35C2E60;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C215D8;
        getCueBall_func_off    = 0x1C1EE58;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F2B9A8;
        GL_width_off    = 0x32B1790;
        GL_height_off    = 0x32B1794;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3544D68;
        GameRuning_off = 0x361C780;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        indexOfObject_func_off    = 0x2149FE0;
        count_func_off    = 0x214978C;
        objectAtIndex_func_off    = 0x214979C;
        inited = true;
    }else if (memcmp(pCode, ByteCode7, sizeof(ByteCode7)) == 0) {
        GameManager_add_offs = 0x34A3DEC;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21617EC);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2164268);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D7D86C;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D7E208;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x201e158
        key_off    = 0x36533E4;
//j_getyph 0x1e8f374
//getyph   = 0x22F3A14;
        proportion_off    = 0x368DBDC;
//str_datBase 0x321cc34
        class_str_data_off = 0x321CCE8;
        isKindOfClass_str_data_off = 0x321CC88;
        CUE_Fource_data_off    = 0x35FEF08;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C44AD8;
        getCueBall_func_off    = 0x1C4235C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F51120;
        GL_width_off    = 0x32EA660;
        GL_height_off    = 0x32EA664;
        CUE_PROPERTIES_ACCURACY_data_off = 0x357F500;
        GameRuning_off = 0x3658978;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        indexOfObject_func_off    = 0x2172810;
        count_func_off    = 0x2171FBC;
        objectAtIndex_func_off    = 0x2171FCC;
        inited = true;
    }else if (memcmp(pCode, ByteCode8, sizeof(ByteCode8)) == 0) {
        GameManager_add_offs = 0x34A3E0C;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21623D4);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2164E50);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D7E454;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D7EDF0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x201ed40
        key_off    = 0x3653404;
//j_getyph 0x1e8ff5c
//getyph   = 0x22F45FC;
        proportion_off    = 0x368DBFC;
//str_datBase 0x321cc50
        class_str_data_off = 0x321CCA0;
        isKindOfClass_str_data_off = 0x321CC68;
        CUE_Fource_data_off    = 0x35FEF28;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C455C8;
        getCueBall_func_off    = 0x1C42E48;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F51D08;
        GL_width_off    = 0x32EA680;
        GL_height_off    = 0x32EA684;
        CUE_PROPERTIES_ACCURACY_data_off = 0x357F520;
        GameRuning_off = 0x3658998;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x80;
        Ball_State    = 0x84;
        indexOfObject_func_off    = 0x21733F8;
        count_func_off    = 0x2172BA4;
        objectAtIndex_func_off    = 0x2172BB4;
        inited = true;
    }else if (memcmp(pCode, ByteCode9, sizeof(ByteCode9)) == 0) {
        GameManager_add_offs = 0x34A3DBC;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21618B8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2164334);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D7D6D0;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D7E070;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x201e26c
        key_off    = 0x36533B4;
//j_getyph 0x1e8f234
//getyph   = 0x22F3ABC;
        proportion_off    = 0x368DBAC;
//str_datBase 0x321cc00
        class_str_data_off = 0x321CCB0;
        isKindOfClass_str_data_off = 0x321CC48;
        CUE_Fource_data_off    = 0x35FEED8;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C447B0;
        getCueBall_func_off    = 0x1C42020;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F5122C;
        GL_width_off    = 0x32EA630;
        GL_height_off    = 0x32EA634;
        CUE_PROPERTIES_ACCURACY_data_off = 0x357F4D0;
        GameRuning_off = 0x3658948;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        indexOfObject_func_off    = 0x21728EC;
        count_func_off    = 0x2172080;
        objectAtIndex_func_off    = 0x2172090;
        inited = true;
    }else if (memcmp(pCode, ByteCode10, sizeof(ByteCode10)) == 0) {
        GameManager_add_offs = 0x349FB0C;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2160144);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2162BC0);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D7C188;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D7CB28;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x201cab0
        key_off    = 0x364F0F4;
//j_getyph 0x1e8dccc
//getyph   = 0x22F236C;
        proportion_off    = 0x36898EC;
//str_datBase 0x32191b0
        class_str_data_off = 0x3219238;
        isKindOfClass_str_data_off = 0x3219258;
        CUE_Fource_data_off    = 0x35FAC18;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C43748;
        getCueBall_func_off    = 0x1C40FD0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F4FA78;
        GL_width_off    = 0x32E6BE0;
        GL_height_off    = 0x32E6BE4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x357B210;
        GameRuning_off = 0x3654688;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        indexOfObject_func_off    = 0x2171168;
        count_func_off    = 0x2170914;
        objectAtIndex_func_off    = 0x2170924;
        inited = true;
    }else if (memcmp(pCode, ByteCode11, sizeof(ByteCode11)) == 0) {
        GameManager_add_offs = 0x349FB0C;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x216040C);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2162E88);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D7C320;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D7CCC0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x201cd48
        key_off    = 0x364F0F4;
//j_getyph 0x1e8de64
//getyph   = 0x22F2624;
        proportion_off    = 0x36898EC;
//str_datBase 0x32191b0
        class_str_data_off = 0x3219238;
        isKindOfClass_str_data_off = 0x3219258;
        CUE_Fource_data_off    = 0x35FAC18;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;

        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C43768;
        getCueBall_func_off    = 0x1C40FCC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F4FD3C;
        GL_width_off    = 0x32E6BE0;
        GL_height_off    = 0x32E6BE4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x357B210;
        GameRuning_off = 0x3654688;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        indexOfObject_func_off    = 0x2171440;
        count_func_off    = 0x2170BEC;
        objectAtIndex_func_off    = 0x2170BFC;
        inited = true;
    }else if (memcmp(pCode, ByteCode12, sizeof(ByteCode12)) == 0) {
        GameManager_add_offs = 0x3382ADC;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x20BA3D8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x20BCE54);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1CDD700;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1CDE0C8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1f75fc8
        key_off    = 0x3514D3C;
//j_getyph 0x1de6a6c
//getyph   = 0x2251474;
        proportion_off    = 0x354F21C;
//str_datBase 0x3126e44
        class_str_data_off = 0x3126ED4;
        isKindOfClass_str_data_off = 0x3126EFC;
        CUE_Fource_data_off    = 0x34C89E8;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1BA1C60;
        getCueBall_func_off    = 0x1B9F518;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1EA8DEC;
        GL_width_off    = 0x31DD830;
        GL_height_off    = 0x31DD834;
        CUE_PROPERTIES_ACCURACY_data_off = 0x344DBD8;
        GameRuning_off = 0x3519D8C;
        indexOfObject_func_off    = 0x20CB414;
        count_func_off    = 0x20CABA8;
        objectAtIndex_func_off    = 0x20CABB8;
        inited = true;
    }else if (memcmp(pCode, ByteCode13, sizeof(ByteCode13)) == 0) {
        GameManager_add_offs = 0x3385EFC;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x20BC180);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x20BEBFC);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1CDEA50;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1CDF410;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1f77d98
        key_off    = 0x35178BC;
//j_getyph 0x1de871c
//getyph   = 0x225321C;
        proportion_off    = 0x3551D9C;
//str_datBase 0x312a834
        class_str_data_off = 0x312A8DC;
        isKindOfClass_str_data_off = 0x312A8E4;
        CUE_Fource_data_off    = 0x34CB4B0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1BA18E8;
        getCueBall_func_off    = 0x1B9F188;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1EAAB00;
        GL_width_off    = 0x31E1470;
        GL_height_off    = 0x31E1474;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3450C48;
        GameRuning_off = 0x351C90C;
        indexOfObject_func_off    = 0x20CD1BC;
        count_func_off    = 0x20CC950;
        objectAtIndex_func_off    = 0x20CC960;
        inited = true;
    }else if (memcmp(pCode, ByteCode14, sizeof(ByteCode14)) == 0) {
        GameManager_add_offs = 0x3386F14;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x20BCD98);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x20BF814);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1CDF668;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1CE0028;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1f789b0
        key_off    = 0x3518914;
//j_getyph 0x1de9334
//getyph   = 0x2253E34;
        proportion_off    = 0x3552DF4;
//str_datBase 0x312b824
        class_str_data_off = 0x312B8CC;
        isKindOfClass_str_data_off = 0x312B8D4;
        CUE_Fource_data_off    = 0x34CC508;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1BA21F0;
        getCueBall_func_off    = 0x1B9FA90;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1EAB718;
        GL_width_off    = 0x31E2460;
        GL_height_off    = 0x31E2464;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3451C80;
        GameRuning_off = 0x351D964;
        indexOfObject_func_off    = 0x20CDDD4;
        count_func_off    = 0x20CD568;
        objectAtIndex_func_off    = 0x20CD578;
        inited = true;
    }else if (memcmp(pCode, ByteCode15, sizeof(ByteCode15)) == 0) {
        GameManager_add_offs = 0x3432234;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x212ADE0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x212D85C);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D4716C;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D47B30;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1fe69ec
        key_off    = 0x35CC320;
//j_getyph 0x1e54dfc
//getyph   = 0x22C01FC;
        proportion_off    = 0x3606714;
//str_datBase 0x31c8338
        class_str_data_off = 0x31C8354;
        isKindOfClass_str_data_off = 0x31C8364;
        CUE_Fource_data_off    = 0x357C658;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C07F80;
        getCueBall_func_off    = 0x1C05844;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F176E8;
        GL_width_off    = 0x3285240;
        GL_height_off    = 0x3285244;
        CUE_PROPERTIES_ACCURACY_data_off = 0x34FD6A0;
        GameRuning_off = 0x35D1370;
        indexOfObject_func_off    = 0x213BE1C;
        count_func_off    = 0x213B5B0;
        objectAtIndex_func_off    = 0x213B5C0;
        inited = true;
    }else if (memcmp(pCode, ByteCode16, sizeof(ByteCode16)) == 0) {
        GameManager_add_offs = 0x3467FE4;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2158850);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x215B2CC);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D74018;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D749E0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x201446c
        key_off    = 0x36086E8;
//j_getyph 0x1e8287c
//getyph   = 0x22EDC6C;
        proportion_off    = 0x3642ADC;
//str_datBase 0x31fc0c8
        class_str_data_off = 0x31FC16C;
        isKindOfClass_str_data_off = 0x31FC124;
        CUE_Fource_data_off    = 0x35B7978;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C34558;
        getCueBall_func_off    = 0x1C31E10;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1F45218;
        GL_width_off    = 0x32B9E50;
        GL_height_off    = 0x32B9E54;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3535860;
        GameRuning_off = 0x360D738;
        indexOfObject_func_off    = 0x216988C;
        count_func_off    = 0x2169020;
        objectAtIndex_func_off    = 0x2169030;
        inited = true;
    }else if (memcmp(pCode, ByteCode17, sizeof(ByteCode17)) == 0) {
        LOGPOS;
        GameManager_add_offs = 0x3489A7C;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2171948);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x21743C4);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1D8BA18;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1D8C3E0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x202cc84
        key_off    = 0x362AF58;
//j_getyph 0x1e9a6e4
//getyph   = 0x2304CA4;
        proportion_off    = 0x366526C;
//str_datBase 0x321d4c4
        class_str_data_off = 0x321D57C;
        isKindOfClass_str_data_off = 0x321D4CC;
        CUE_Fource_data_off    = 0x35DA1D0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1C4B950;
        getCueBall_func_off    = 0x1C49200;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x6563726F;
//virtualSize    = 0x1F5D070;
        GL_width_off    = 0x32DB360;
        GL_height_off    = 0x32DB364;
        CUE_PROPERTIES_ACCURACY_data_off = 0x35572E8;
        GameRuning_off = 0x362FFA8;
        indexOfObject_func_off    = 0x2182984;
        count_func_off    = 0x2182118;
        objectAtIndex_func_off    = 0x2182128;
        inited = true;
    }else if (memcmp(pCode, ByteCode18, sizeof(ByteCode18)) == 0) {
         LOGPOS;
         GameManager_add_offs = 0x351E954;
         *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21D92C0);
         *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x21DBD3C);
         mVisualCue_off    = 0x2AC;
         visualGuide_off    = 0x280;
         //Update_visualGuide    = 0x1DED610;
         isNoMoving_off    = 0x20;
         aimAngle_off    = 0x18;
         //update_visualGuide    = 0x1DEDFD8;
         visualGuide_Table_off    = 0x0;
         virtureCueBall_off    = 0x4;
         isKindOfClass_off    = 0x22;
         visualGuide_currtype_off    = 0x10;
         //GetKeyOff_call 0x2094784
         key_off    = 0x36C2040;
         //j_getyph 0x1f02198
         //getyph   = 0x236C854;
         proportion_off    = 0x36FC374;
         //str_datBase 0x32a84f4
         class_str_data_off = 0x32A85A4;
         isKindOfClass_str_data_off = 0x32A84FC;
         CUE_Fource_data_off    = 0x36708B0;
         CueBall_mov_line_off = 0x80;
         BallALinePos_off  = 0xA0;
         BallBLinePos_off  = 0xC0;
         Table_tableBounds_off    = 0x2D0;
         Table_visualTableOrigin_off    = 0x320;
         Table_Balls_off    = 0x2A0;
         findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1CA8A90;
         getCueBall_func_off    = 0x1CA6340;
         Ball_position_off    = 0x20;
         Ball_Velocity_off    = 0x30;
         Ball_Type    = 0x7C;
         Ball_State    = 0x80;
         BallBallCollision_ballB_off    = 0x1C;
         Collision_time_off    = 0x8;
         //virtualSize    = 0x1FC4B10;
         GL_width_off    = 0x3368440;
         GL_height_off    = 0x3368444;
         CUE_PROPERTIES_ACCURACY_data_off = 0x35EB658;
         GameRuning_off = 0x36C7090;
         indexOfObject_func_off    = 0x21EA308;
         count_func_off    = 0x21E9AB4;
         objectAtIndex_func_off    = 0x21E9AC4;
         inited = true;
     }else if (memcmp(pCode, ByteCode19, sizeof(ByteCode19)) == 0) {
        LOGPOS;
        GameManager_add_offs = 0x3520974;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21DA4C0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x21DCF3C);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1DEE7E4;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1DEF1A8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x2095a14
        key_off    = 0x36C4070;
//j_getyph 0x1f03324
//getyph   = 0x236DA44;
        proportion_off    = 0x36FE3A4;
//str_datBase 0x32aa514
        class_str_data_off = 0x32AA54C;
        isKindOfClass_str_data_off = 0x32AA5CC;
        CUE_Fource_data_off    = 0x36728E0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1CA9B08;
        getCueBall_func_off    = 0x1CA73B0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1FC5D70;
        GL_width_off    = 0x336A460;
        GL_height_off    = 0x336A464;
        CUE_PROPERTIES_ACCURACY_data_off = 0x35ED688;
        GameRuning_off = 0x36C90C0;
        indexOfObject_func_off    = 0x21EB4F8;
        count_func_off    = 0x21EACA4;
        objectAtIndex_func_off    = 0x21EACB4;
        inited = true;
    } else if (memcmp(pCode, ByteCode20, sizeof(ByteCode20)) == 0) {

        GameManager_add_offs = 0x351F974;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21D99E0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x21DC45C);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1DEDCB8;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1DEE680;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x2094ebc
        key_off    = 0x36C3070;
//j_getyph 0x1f0297c
//getyph   = 0x236CF14;
        proportion_off    = 0x36FD3A4;
//str_datBase 0x32a9514
        class_str_data_off = 0x32A956C;
        isKindOfClass_str_data_off = 0x32A9594;
        CUE_Fource_data_off    = 0x36718E0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1CA92E8;
        getCueBall_func_off    = 0x1CA6BA4;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1FC5228;
        GL_width_off    = 0x3369460;
        GL_height_off    = 0x3369464;
        CUE_PROPERTIES_ACCURACY_data_off = 0x35EC688;
        GameRuning_off = 0x36C80C0;
        indexOfObject_func_off    = 0x21EAA00;
        count_func_off    = 0x21EA1AC;
        objectAtIndex_func_off    = 0x21EA1BC;
        inited = true;
    } else if (memcmp(pCode, ByteCode21, sizeof(ByteCode21)) == 0) {
        GameManager_add_offs = 0x3518584;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21E3138);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x21E5BB8);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1DF71E8;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1DF7BB0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x209e594
        key_off    = 0x36BD940;
//j_getyph 0x1f0c014
//getyph   = 0x236974C;
        proportion_off    = 0x36F7C74;
//str_datBase 0x32a1d84
        class_str_data_off = 0x32A1DF4;
        isKindOfClass_str_data_off = 0x32A1E3C;
        CUE_Fource_data_off    = 0x366BFA0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1CB34B0;
        getCueBall_func_off    = 0x1CB0D64;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x1FCE9E8;
        GL_width_off    = 0x3361CD0;
        GL_height_off    = 0x3361CD4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x35E6688;
        GameRuning_off = 0x36C2990;
        indexOfObject_func_off    = 0x21F4168;
        count_func_off    = 0x21F38FC;
        objectAtIndex_func_off    = 0x21F390C;

        inited = true;
    } else if (memcmp(pCode, ByteCode22, sizeof(ByteCode22)) == 0) {

        GameManager_add_offs = 0x355E208;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x220F288);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2211D08);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E22E88;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1E23848;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
        //GetKeyOff_call 0x20ca7f4
        key_off    = 0x3706070;
        //j_getyph 0x1f389f8
        //getyph   = 0x23957FC;
        proportion_off    = 0x37403A4;
        //str_datBase 0x32e7ee4
        class_str_data_off = 0x32E7F7C;
        isKindOfClass_str_data_off = 0x32E7F3C;
        CUE_Fource_data_off    = 0x36B4338;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1CE0B38;
        getCueBall_func_off    = 0x1CDE3B4;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x1FFAC9C;
        GL_width_off    = 0x33A8920;
        GL_height_off    = 0x33A8924;
        CUE_PROPERTIES_ACCURACY_data_off = 0x362E118;
        GameRuning_off = 0x370B0C0;
        indexOfObject_func_off    = 0x22202D8;
        count_func_off    = 0x221FA6C;
        objectAtIndex_func_off    = 0x221FA7C;

        inited = true;
    } else if (memcmp(pCode, ByteCode23, sizeof(ByteCode23)) == 0) {

        GameManager_add_offs = 0x3519584;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x21E34E8);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x21E5F64);
        mVisualCue_off    = 0x2AC;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1DF7224;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1DF7BE0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    =  0x10;
        //GetKeyOff_call 0x209e948
        key_off    = 0x36BE940;
        //j_getyph 0x1f0c324
        //getyph   = 0x2369AF4;
        proportion_off    = 0x36F8C74;
        //str_datBase 0x32a2d84
        class_str_data_off = 0x32A2DAC;
        isKindOfClass_str_data_off = 0x32A2DD4;
        CUE_Fource_data_off    = 0x366CFA0;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1CB3740;
        getCueBall_func_off    = 0x1CB1000;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x1FCECE0;
        GL_width_off    = 0x3362CD0;
        GL_height_off    = 0x3362CD4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x35E7688;
        GameRuning_off = 0x36C3990;
        indexOfObject_func_off    = 0x21F451C;
        count_func_off    = 0x21F3CB0;
        objectAtIndex_func_off    = 0x21F3CC0;

        inited = true;
    } else if (memcmp(pCode, ByteCode24, sizeof(ByteCode24)) == 0) {

        GameManager_add_offs = 0x3602338;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2277110);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2279B8C);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E83B24;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1E848D8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
        //GetKeyOff_call 0x1e84f90
        key_off    = 0x2EA7E14;
        //j_getyph 0x2279b8c
        //getyph   = 0xD;
        proportion_off    = 0x1026F7B50;
        //str_datBase 0x33876fc
        class_str_data_off = 0x3387764;
        isKindOfClass_str_data_off = 0x338777C;
        CUE_Fource_data_off    = 0x375D808;
        CueBall_mov_line_off = 0x90;
        BallALinePos_off  = 0xB0; // ??
        BallBLinePos_off  = 0xD0; // ??
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1D39D60;
        getCueBall_func_off    = 0x1D375DC;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8; //
        //virtualSize    = 0x20625EC;
        GL_width_off    = 0x344B430;
        GL_height_off    = 0x344B434;
        CUE_PROPERTIES_ACCURACY_data_off = 0x36D33B0;
        GameRuning_off = 0x37B5710;
        indexOfObject_func_off    = 0x2288144;
        count_func_off    = 0x22878D8;
        objectAtIndex_func_off    = 0x22878E8;

        inited = true;
    } else if (memcmp(pCode, ByteCode25, sizeof(ByteCode25)) == 0) {

        GameManager_add_offs = 0x3611490;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2281468);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2283EE4);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E8DBDC;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1E8E9F0;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
        //GetKeyOff_call 0x1e8f018
        key_off    = 0x2EB4DE8;
        //j_getyph 0x2283ee4
        //getyph   = 0xD;
        proportion_off    = 0x102702798;
        //str_datBase 0x33964bc
        class_str_data_off = 0x3396584;
        isKindOfClass_str_data_off = 0x33964EC;
        CUE_Fource_data_off    = 0x376D070;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1D43858;
        getCueBall_func_off    = 0x1D40A04;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x206C9AC;
        GL_width_off    = 0x345A200;
        GL_height_off    = 0x345A204;
        CUE_PROPERTIES_ACCURACY_data_off = 0x36E2C18;
        GameRuning_off = 0x37C4F78;
        indexOfObject_func_off    = 0x22924B4;
        count_func_off    = 0x2291C60;
        objectAtIndex_func_off    = 0x2291C70;

        inited = true;
    } else if (memcmp(pCode, ByteCode26, sizeof(ByteCode26)) == 0) {

        GameManager_add_offs = 0x36114A0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2281630);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x22840AC);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E8DF3C;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1E8ED50;
        visualGuide_Table_off    = 0x0; //
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;//
        //GetKeyOff_call 0x1e8f390
        key_off    = 0x2EB4DE8;
        //j_getyph 0x22840ac
        //getyph   = 0xD;
        proportion_off    = 0x102702948;
        //str_datBase 0x33964cc
        class_str_data_off = 0x339654C;
        isKindOfClass_str_data_off = 0x33964CC;
        CUE_Fource_data_off    = 0x376D080;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        //pData2 0x1e8f308
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1D43D28;
        getCueBall_func_off    = 0x1D40ED8;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x206CA60;
        GL_width_off    = 0x345A210;
        GL_height_off    = 0x345A214;
        CUE_PROPERTIES_ACCURACY_data_off = 0x36E2C28;
        GameRuning_off = 0x37C4F88;
        indexOfObject_func_off    = 0x2292658;
        count_func_off    = 0x2291DFC;
        objectAtIndex_func_off    = 0x2291E0C;

        inited = true;
    } else if (memcmp(pCode, ByteCode27, sizeof(ByteCode27)) == 0) {

        GameManager_add_offs = 0x3612490;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2281920);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x22843A0);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E8DEA4;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1E8ECB8;
        visualGuide_Table_off    = 0x0; //
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10; //
        //GetKeyOff_call 0x1e8f2e8
        key_off    = 0x2EB5DE8;
        //j_getyph 0x22843a0
        //getyph   = 0xD;
        proportion_off    = 0x1027034A8;
        //str_datBase 0x33974bc
        class_str_data_off = 0x3397534;
        isKindOfClass_str_data_off = 0x339757C;
        CUE_Fource_data_off    = 0x376E070;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        //pData2 0x1e8f264
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1D43BD0;
        getCueBall_func_off    = 0x1D40D48;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x6563726F;
        //virtualSize    = 0x206CE34;
        GL_width_off    = 0x345B200;
        GL_height_off    = 0x345B204;
        CUE_PROPERTIES_ACCURACY_data_off = 0x36E3C18;
        GameRuning_off = 0x37C5F78;
        indexOfObject_func_off    = 0x2292968;
        count_func_off    = 0x22920FC;
        objectAtIndex_func_off    = 0x229210C;

        inited = true;
    } else if (memcmp(pCode, ByteCode28, sizeof(ByteCode28)) == 0) {

        GameManager_add_offs = 0x362EBF0;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2296A90);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2299510);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1EA0F94;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1EA1DA8;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        //pData2    = 0x1EA1FF0;
        visualGuide_currtype_off    = 0x10;
        //GetKeyOff_call 0x1ea23d8
        key_off    = 0x2ECDDAC;
        //j_getyph 0x2299510
        //getyph   = 0xD;
        proportion_off    = 0x102718688;
        //str_datBase 0x33b39bc
        class_str_data_off = 0x33B3A04;
        isKindOfClass_str_data_off = 0x33B39CC;
        CUE_Fource_data_off    = 0x378BD58;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        //pData2 0x1ea2354
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1D56368;
        getCueBall_func_off    = 0x1D53510;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x2081F80;
        GL_width_off    = 0x34778C0;
        GL_height_off    = 0x34778C4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x3701540;
        GameRuning_off = 0x37E3CA8;
        indexOfObject_func_off    = 0x22A7AB0;
        count_func_off    = 0x22A7254;
        objectAtIndex_func_off    = 0x22A7264;

        inited = true;
    } else if (memcmp(pCode, ByteCode29, sizeof(ByteCode29)) == 0) {

        GameManager_add_offs = 0x362D098;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2295318);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2297D94);
        mVisualCue_off    = 0x2C0;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E9F6CC;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1EA04DC;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        //pData2    = 0x1EA0724;
        visualGuide_currtype_off    = 0x10;
        //GetKeyOff_call 0x1ea0b10
        key_off    = 0x2ECCDAC;
        //j_getyph 0x2297d94
        //getyph   = 0xD;
        proportion_off    = 0x102716D60;
        //str_datBase 0x33b205c
        class_str_data_off = 0x33B20CC;
        isKindOfClass_str_data_off = 0x33B20B4;
        CUE_Fource_data_off    = 0x378A258;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        //pData2 0x1ea0a88
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x320;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x1D548A8;
        getCueBall_func_off    = 0x1D51A50;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x2080750;
        GL_width_off    = 0x3475FE0;
        GL_height_off    = 0x3475FE4;
        CUE_PROPERTIES_ACCURACY_data_off = 0x36FFA40;
        GameRuning_off = 0x37E2240;
        indexOfObject_func_off    = 0x22A6354;
        count_func_off    = 0x22A5AE8;
        objectAtIndex_func_off    = 0x22A5AF8;

        inited = true;
    } else if (memcmp(pCode, ByteCode30, sizeof(ByteCode30)) == 0) {

        GameManager_add_offs = 0x365AD30;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x22AB084);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x22ADB00);
        mVisualCue_off    = 0x2DC;
        visualGuide_off    = 0x280;
        //Update_visualGuide    = 0x1E7B6F4;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
        //update_visualGuide    = 0x1E7C50C;
        visualGuide_Table_off    = 0x0;
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
        //GetKeyOff_call 0x1e7cb40
        key_off    = 0x2EED1A4;
        //j_getyph 0x22adb00
        //getyph   = 0xD;
        proportion_off    = 0x1027349F0;
        //str_datBase 0x33df70c
        class_str_data_off = 0x33DF74C;
        isKindOfClass_str_data_off = 0x33DF78C;
        CUE_Fource_data_off    = 0x37BC798;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x314;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1D24F00;
        getCueBall_func_off = 0x1D2251C;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
        //virtualSize    = 0x20A8900;
        GL_width_off    = 0x34A4160;
        GL_height_off    = 0x34A4164;
        CUE_PROPERTIES_ACCURACY_data_off = 0x372E808;
        GameRuning_off = 0x3814DC0;
        indexOfObject_func_off    = 0x22BC0C0;
        count_func_off    = 0x22BB854;
        objectAtIndex_func_off    = 0x22BB864;

        inited = true;
    } else if (memcmp(pCode, ByteCode31, sizeof(ByteCode31)) == 0) {

        GameManager_add_offs = 0x354CA38;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x220F8A0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x221231C);
        mVisualCue_off    = 0x2DC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1DDD62C;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1DDE43C;
        visualGuide_Table_off    = 0x0;//修正有错误
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;

//GetKeyOff_call 0x1ddea70
        key_off    = 0x36F84F0;//修正有错误
//j_getyph 0x221231c
//getyph   = 0xD;
        proportion_off    = 0x37304CC;//修正有错误
//str_datBase 0x32d755c
        class_str_data_off = 0x32D75F4;
        isKindOfClass_str_data_off = 0x32D7564;
        CUE_Fource_data_off    = 0x36A5A20;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8;
        BallBLinePos_off  = 0xD8;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x200D1C0;
        GL_width_off    = 0x3399280;
        GL_height_off    = 0x3399284;
        CUE_PROPERTIES_ACCURACY_data_off = 0x361AAC0;
        GameRuning_off = 0x36FD540;
        indexOfObject_func_off    = 0x22208CC;
        count_func_off    = 0x2220060;
        objectAtIndex_func_off    = 0x2220070;

///修正
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x314;
        Table_Balls_off    = 0x2A0;
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1C87750;
        getCueBall_func_off = 0x1C84D04;
        visualGuide_currtype_off    = 0x10 ;

        inited = true;
    }else if (memcmp(pCode, ByteCode32, sizeof(ByteCode32)) == 0) {
        GameManager_add_offs = 0x354EAB8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x2210810);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x221328C);
        mVisualCue_off    = 0x2DC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1DDE534;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1DDF34C;
        visualGuide_Table_off    = 0x0; //修正
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1ddf980
        key_off    = 0x2E2A140;
//j_getyph 0x221328c
//getyph   = 0xD;
        proportion_off    = 0x102699C20;
//str_datBase 0x32d95dc
        class_str_data_off = 0x32D966C;
        isKindOfClass_str_data_off = 0x32D9644;
        CUE_Fource_data_off    = 0x36A7AA0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8; //修正
        BallBLinePos_off  = 0xD8; //修正
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x314;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x200E100;
        GL_width_off    = 0x339B300;
        GL_height_off    = 0x339B304;
        CUE_PROPERTIES_ACCURACY_data_off = 0x361CB40;
        GameRuning_off = 0x36FF5C0;
        indexOfObject_func_off    = 0x2221860;
        count_func_off    = 0x2220FF4;
        objectAtIndex_func_off    = 0x2221004;

//修正
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1C88128;
        getCueBall_func_off = 0x1C85728;

        inited = true;
    }else if (memcmp(pCode, ByteCode33, sizeof(ByteCode33)) == 0) {
        GameManager_add_offs = 0x354DAB8;
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x220FED0);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x2212950);
        mVisualCue_off    = 0x2DC;
        visualGuide_off    = 0x280;
//Update_visualGuide    = 0x1DDD89C;
        isNoMoving_off    = 0x20;
        aimAngle_off    = 0x18;
//update_visualGuide    = 0x1DDE6B4;
        visualGuide_Table_off    = 0x0; ////修正
        virtureCueBall_off    = 0x4;
        isKindOfClass_off    = 0x22;
        visualGuide_currtype_off    = 0x10;
//GetKeyOff_call 0x1ddece8
        key_off    = 0x2E29140;
//j_getyph 0x2212950
//getyph   = 0xD;
        proportion_off    = 0x102699408;
//str_datBase 0x32d85dc
        class_str_data_off = 0x32D8614;
        isKindOfClass_str_data_off = 0x32D8694;
        CUE_Fource_data_off    = 0x36A6AA0;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off  = 0xB8; //修正
        BallBLinePos_off  = 0xD8; //修正
        Table_tableBounds_off    = 0x2D0;
        Table_visualTableOrigin_off    = 0x314;
        Table_Balls_off    = 0x2A0;
        Ball_position_off    = 0x20;
        Ball_Velocity_off    = 0x30;
        Ball_Type    = 0x7C;
        Ball_State    = 0x80;
        BallBallCollision_ballB_off    = 0x1C;
        Collision_time_off    = 0x8;
//virtualSize    = 0x200D778;
        GL_width_off    = 0x339A300;
        GL_height_off    = 0x339A304;
        CUE_PROPERTIES_ACCURACY_data_off = 0x361BB40;
        GameRuning_off = 0x36FE5C0;
        indexOfObject_func_off    = 0x2220EF8;
        count_func_off    = 0x222068C;
        objectAtIndex_func_off    = 0x222069C;

//修正
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1C87180;
        getCueBall_func_off = 0x1C84790;

        inited = true;
    }else if (memcmp(pCode, ByteCode34, sizeof(ByteCode34)) == 0) {
        GameManager_add_offs = 0x357D6D8;
        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x2223890);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x222630C);
        mVisualCue_off = 0x2DC;
        visualGuide_off = 0x280;
//Update_visualGuide    = 0x1DF136C;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;
//update_visualGuide    = 0x1DF2184;
        visualGuide_Table_off = 0x0;
        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        visualGuide_currtype_off = 0x10;
//GetKeyOff_call 0x1df27b8
        key_off = 0x372AD70;
//j_getyph 0x222630c
//getyph   = 0xD;
        proportion_off = 0x3762EC4;
//str_datBase 0x330802c
        class_str_data_off = 0x33080FC;
        isKindOfClass_str_data_off = 0x330804C;
        CUE_Fource_data_off = 0x36D8298;
        CueBall_mov_line_off = 0x98;
        BallALinePos_off = 0xB8;
        BallBLinePos_off = 0xD8;
        Table_tableBounds_off = 0x2D0;
        Table_visualTableOrigin_off = 0x314;
        Table_Balls_off = 0x2A0;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        Ball_Type = 0x7C;
        Ball_State = 0x80;
        BallBallCollision_ballB_off = 0x1C;
        Collision_time_off = 0x8;
//virtualSize    = 0x20210F0;
        GL_width_off = 0x33C9D50;
        GL_height_off = 0x33C9D54;
        CUE_PROPERTIES_ACCURACY_data_off = 0x364BDA0;
        GameRuning_off = 0x372FDC0;
        indexOfObject_func_off = 0x22348AC;
        count_func_off = 0x2234050;
        objectAtIndex_func_off = 0x2234060;

//修正
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1C9A5E0;
        getCueBall_func_off = 0x1C97BD8;
        inited = true;
    } else if (memcmp(pCode, ByteCode35, sizeof(ByteCode35)) == 0) {
        GameManager_add_offs = 0x32387C8;
        *(u_long *) (&Get_Global_Class_func) = (u_long) (handleandroid->base + 0x1F3E8BC);
        *(u_long *) (&get_class_Func) = (u_long) (handleandroid->base + 0x1F41338);
        mVisualCue_off = 0x2B0;
        visualGuide_off = 0x258;
//Update_visualGuide    = 0x1DF136C;
        isNoMoving_off = 0x20;
        aimAngle_off = 0x18;
//update_visualGuide    = 0x1DF2184;
        visualGuide_Table_off = 0x0;
        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        visualGuide_currtype_off = 0x10;

//GetKeyOff_call 0x1df27b8
        key_off = 0x33336D4;
//j_getyph 0x222630c
//getyph   = 0xD;
        proportion_off = 0x335FB0C;

//str_datBase 0x330802c
        class_str_data_off = 0x3027BB0;
        isKindOfClass_str_data_off = 0x3027BB8;
        CUE_Fource_data_off = 0x3309EE8;

        CueBall_mov_line_off = 0x98;
        BallALinePos_off = 0xB8;
        BallBLinePos_off = 0xD8;

        Table_tableBounds_off = 0x2A0;
        Table_visualTableOrigin_off = 0x2E4;
        Table_Balls_off = 0x274;
        Ball_position_off = 0x20;
        Ball_Velocity_off = 0x30;
        Ball_Type = 0x7C;
        Ball_State = 0x80;
        BallBallCollision_ballB_off = 0x1C;
        Collision_time_off = 0x8;
//virtualSize    = 0x20210F0;
        GL_width_off    = 0x30BB2B8;
        GL_height_off    = 0x30BB2BC;
        CUE_PROPERTIES_ACCURACY_data_off = 0x32B4558;
        GameRuning_off = 0x33384CC;
        indexOfObject_func_off    = 0x1F4F8DC;
        count_func_off    = 0x1F4F088;
        objectAtIndex_func_off    = 0x1F4F098;

//修正
        findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x19D63E0;
        getCueBall_func_off = 0x19D39E4;
        inited = true;
    }
#endif
    return;
}
void  *  EBallHelper::worker_V_16_176(void *MyClase)
{
    EBallHelper * point = (EBallHelper *)MyClase;
    int *  resout;
    point->handleandroid = 0;
    while(!point->handleandroid)
    {
        sleep(1);
        if(!point->handleandroid) point->handleandroid = yp_dlopen("libgame-BPM-GooglePlay-Gold-Release-Module-");
    }
    LOGPOS;
    point->init_dataBase();
    return 0;
}


void strReplace(std::string &strBase, std::string strSrc, std::string strDes)
{
    std::string::size_type pos = 0;
    std::string::size_type srcLen = strSrc.size();
    std::string::size_type desLen = strDes.size();
    pos=strBase.find(strSrc, pos);
    while ((pos != std::string::npos))
    {
        strBase.replace(pos, srcLen, strDes);
        pos=strBase.find(strSrc, (pos+desLen));
    }
}

cJSON *cJSONRootcustom;
int getJsonInt(const char *string) {
    cJSON *cjson = cJSON_GetObjectItem(cJSONRootcustom, string);
    if (NULL != cjson) {
        if (cJSON_Number == cjson->type) {
            return cjson->valueint;
        }
    }
    return 0;
}

std::string getJsonString(const char *string) {
    cJSON *cjson = cJSON_GetObjectItem(cJSONRootcustom, string);
    if (NULL != cjson) {
        if (cJSON_String == cjson->type) {
            return cjson->valuestring;
        }
    }
    return nullptr;
}

// https://zhangzc.blog.csdn.net/article/details/78901478?utm_medium=distribute.pc_relevant.none-task-blog-BlogCommendFromBaidu-1.control&depth_1-utm_source=distribute.pc_relevant.none-task-blog-BlogCommendFromBaidu-1.control
int hexStrToByte(const char s[],unsigned char bits[]) {
    int i,n = 0;
    for(i = 0; s[i]; i += 2) {
        if(s[i] >= 'A' && s[i] <= 'F')
            bits[n] = s[i] - 'A' + 10;
        else bits[n] = s[i] - '0';
        if(s[i + 1] >= 'A' && s[i + 1] <= 'F')
            bits[n] = (bits[n] << 4) | (s[i + 1] - 'A' + 10);
        else bits[n] = (bits[n] << 4) | (s[i + 1] - '0');
        ++n;
    }
    return n;
}

int EBallHelper::init_remoteData(std::string strJson) {

    if (inited) {
        return 1;
    }
    if (!handleandroid) {
        return 2;
    }

    unsigned char *pCode = 0;
#if defined(__LP64__)
    pCode = (unsigned char *)(handleandroid->base + 0x2A8BE50);
#else
    pCode = (unsigned char *) (handleandroid->base + 0x1612660);
#endif

    cJSONRootcustom = cJSON_Parse(strJson.c_str());
    // 使用替换把0x和逗号去掉
    std::string ByteCode = getJsonString("ByteCode");
    strReplace(ByteCode, "0x", "");
    strReplace(ByteCode, ",", "");
    strReplace(ByteCode, " ", "");
    unsigned char bits[16]  = {0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc};
    hexStrToByte(ByteCode.c_str(), bits);

    std::string soname = getJsonString("soname");

    if(memcmp(pCode, bits, sizeof(bits)) == 0 && (strstr(handleandroid->soname, soname.c_str())))
    {
        LOGE("[init_remoteData] match");
        GameManager_add_offs = getJsonInt("GameManager_add_offs");
        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + getJsonInt("Get_Global_Class_func"));
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + getJsonInt("get_class_Func"));
        mVisualCue_off    = getJsonInt("mVisualCue_off");;
        visualGuide_off    = getJsonInt("visualGuide_off");
        //Update_visualGuide    = 0x3329E40;
        isNoMoving_off    = getJsonInt("isNoMoving_off");
        aimAngle_off    = getJsonInt("aimAngle_off");
        //update_visualGuide    = 0x332A680;
        visualGuide_Table_off    = getJsonInt("visualGuide_Table_off");
        virtureCueBall_off    = getJsonInt("virtureCueBall_off");
        isKindOfClass_off    = getJsonInt("isKindOfClass_off");
        visualGuide_currtype_off    = getJsonInt("visualGuide_currtype_off");
        //update_visualGuide    = 0x332A680;
        //GetKeyOff_call 0x3588bdc
        key_off    = getJsonInt("key_off");
        //j_getyph 0x341d858
        //getyph   = 0x381DDD8;
        proportion_off    = getJsonInt("proportion_off");
        //str_datBase 0x4eecaf8
        class_str_data_off = getJsonInt("class_str_data_off");
        isKindOfClass_str_data_off = getJsonInt("isKindOfClass_str_data_off");
        CUE_Fource_data_off    = getJsonInt("CUE_Fource_data_off");
        CueBall_mov_line_off = getJsonInt("CueBall_mov_line_off");
        BallALinePos_off  = getJsonInt("BallALinePos_off");
        BallBLinePos_off  = getJsonInt("BallBLinePos_off");
        Table_tableBounds_off    = getJsonInt("Table_tableBounds_off");
        Table_visualTableOrigin_off    = getJsonInt("Table_visualTableOrigin_off");
        Table_Balls_off    = getJsonInt("Table_Balls_off");
        findFirstCollisionBall_timeSliceFraction_playSound_func_off    = getJsonInt("findFirstCollisionBall_timeSliceFraction_playSound_func_off");
        getCueBall_func_off    = getJsonInt("getCueBall_func_off");
        Ball_position_off    = getJsonInt("Ball_position_off");
        Ball_Velocity_off    = getJsonInt("Ball_Velocity_off");
        Ball_Type    = getJsonInt("Ball_Type");
        Ball_State    = getJsonInt("Ball_State");
        BallBallCollision_ballB_off    = getJsonInt("BallBallCollision_ballB_off");
        Collision_time_off    = getJsonInt("Collision_time_off");
        //virtualSize    = 0x34CCEF0;
        GL_width_off    = getJsonInt("GL_width_off");
        GL_height_off   = getJsonInt("GL_height_off");
        CUE_PROPERTIES_ACCURACY_data_off = getJsonInt("CUE_PROPERTIES_ACCURACY_data_off");
        GameRuning_off = getJsonInt("GameRuning_off");
        indexOfObject_func_off    = getJsonInt("indexOfObject_func_off");
        count_func_off    = getJsonInt("count_func_off");
        objectAtIndex_func_off    = getJsonInt("objectAtIndex_func_off");

        inited = true;
        return 3;
    }
    return 4;
}

