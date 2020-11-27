//
// Created by WYP on 2019/8/5.
//

#include <sys/mman.h>
#include <pthread.h>
#include "EBallHelper.h"
#include <math.h>
#include <sys/stat.h>
#include <dlfcn.h>
#include <syscall.h>
#include <dirent.h>
#include <sys/socket.h>
#include <unwind.h>
#if defined(__LP64__)
    #define Gl_type double
#else
    #define Gl_type float
#endif

#define HOOK_ADD(add, func) MSHookFunction((void *) (add), (void *) new_##func,(void **) &orig_##func);

int My_CInMemoryBoosterData_Get_count(u_long th_s)
{
    return 100;
}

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
    size_data = 500;
    tmpdata = (char*)malloc(size_data);
    virtureCueBall_size = (BallSize+(5* sizeof(u_long)));
    virtureCueBall = (u_long)malloc(virtureCueBall_size);
    memset((void*)virtureCueBall,0,virtureCueBall_size);

    getResourcePath = 0;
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

void  EBallHelper::MY_get_BallA_BallB_line(u_long visualGuide_add,double * BallA,double * BallB)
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
void  EBallHelper::Get_BallA_BallB(float * BallALinePosition,float * BallBLinePosition,float * BallBRebound_Position,float width ,float height)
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
                    double Ball_a[4] = {0.0l};
                    double Ball_b[4] = {0.0l};
                    float Ball_a_gl[4] = {0.0f};
                    float Ball_b_gl[4] = {0.0f};
                    MY_get_BallA_BallB_line(visualGuide_add,Ball_a,Ball_b);
                    safe_read(u_long,Table,visualGuide_add,visualGuide_Table_off)
                    //u_long Table = *(u_long*)(visualGuide_add + visualGuide_Table_off);
                    if(!isValidPtr(Table))
                        return;
                    Gl_type * visualTableOrigin =  (Gl_type * )(Table + Table_visualTableOrigin_off);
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
                    GL_Positon_2_Screen_Position(&BallALinePosition[0],&BallALinePosition[1],Ball_a_gl[0],Ball_a_gl[1],width,height);
                    GL_Positon_2_Screen_Position(&BallALinePosition[2],&BallALinePosition[3],Ball_a_gl[2],Ball_a_gl[3],width,height);
                    GL_Positon_2_Screen_Position(&BallBLinePosition[0],&BallBLinePosition[1],Ball_b_gl[0],Ball_b_gl[1],width,height);
                    GL_Positon_2_Screen_Position(&BallBLinePosition[2],&BallBLinePosition[3],Ball_b_gl[2],Ball_b_gl[3],width,height);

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
        safe_readex(float,proportion,handleandroid->base,proportion_off)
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
    } else if(memcmp(pCode, ByteCode20, sizeof(ByteCode20)) == 0 && (strstr(handleandroid->soname,"-2336.so")))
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
    }
#else
    pCode = (unsigned char *)(handleandroid->base + 0x1612660);
    unsigned char ByteCode[16]  ={0x94,0x03,0x9F,0xE5,0x00,0x00,0x8F,0xE0,0x74,0xF8,0x1C,0xEB,0x00,0x40,0xA0,0xE1};//4.5.2
    if(memcmp(pCode, ByteCode, sizeof(ByteCode)) == 0)
    {
        GameManager_add_offs = 0x2E71E54;
        mVisualCue_off    = 0x2A8;
        visualGuide_off   = 0x27C;
        CueBall_mov_line_off = 0x80;
        BallALinePos_off  = 0xA0;
        BallBLinePos_off  = 0xC0;
        isNoMoving_off = 0x20;
        aimAngle_off  = 0x18;

        visualGuide_Table_off = 0;
        Table_visualTableOrigin_off = 0x318;
        Table_tableBounds_off = 0x2C8;

        key_off = 0x2FE4300;
        proportion_off = 0x301E35C;

        GL_width_off   = 0x2CC8E90;
        GL_height_off  = 0x2CC8E94;

        virtureCueBall_off = 0x4;
        isKindOfClass_off = 0x22;
        Ball_position_off  = 0x20;
        Ball_Velocity_off  = 0x30;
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

        *(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x1D50840);
        *(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x1D532BC);
        GameRuning_off = 0x2FE9894;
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

    *(u_long*)(&(point->getResourcePath)) = (u_long)yp_dlsym(point->handleandroid,"getResourcePath");
/**
 * Hook方案逻辑
#if defined(__LP64__)
    *(double*)(point->handleandroid->base + 0x4D38A78) = 8;

//    unsigned char ByteCode[12] ={0xF4,0x4F,0x02,0xA9,0xFD,0x7B,0x03,0xA9,0xFD,0xC3,0x00,0x91};
//    unsigned char *pCode = (unsigned char *) (point->handleandroid->base + 0x2CEE9C0);
//    if (memcmp(pCode, ByteCode, sizeof(ByteCode)) == 0) {
//        #define Get_baes_2C7901C_off_def 0x2C7901C
//        #define GetClass_25EDF00_off_def 0x25EDF00
//        #define ZTIN4pool8services17IOwnedCuesServiceE_add_off_def 0x3D43A20
//        #define old_getAimForCue_def 0x2609E38
//
//    }
#else
    *(double*)(point->handleandroid->base + 0x2F94A08) = 8;
//  *(double*)(handleandroid->base + 0x2F94A08) = 8;
//    unsigned char ByteCode[12] ={0xE9,0xD5,0x11,0xEB,0x00,0x20,0xA0,0xE1,0x05,0x00,0xA0,0xE1};
//    unsigned char *pCode = (unsigned char *) (point->handleandroid->base + 0x18DDB10);
//    if (memcmp(pCode, ByteCode, sizeof(ByteCode)) == 0) {
//        #define Get_baes_2C7901C_off_def 0x1857264
//        #define GetClass_25EDF00_off_def 0x10D2D38
//        #define ZTIN4pool8services17IOwnedCuesServiceE_add_off_def 0x2772FCC
//        #define old_getAimForCue_def 0x010F31D0
//    }
#endif

//    while (myNew_Hook(
//            point->handleandroid,
//            Get_baes_2C7901C_off_def,
//            GetClass_25EDF00_off_def,
//            ZTIN4pool8services17IOwnedCuesServiceE_add_off_def,
//            old_getAimForCue_def
//    ) == 0)
//    {
//
//        sleep(1);
//    }

    yp_dlclose(point->handleandroid);
    point->handleandroid = 0;
    */


    return 0;
}

