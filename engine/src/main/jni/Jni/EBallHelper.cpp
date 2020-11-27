#include <sys/types.h>
#include <pthread.h>
#include <Foundation/Log.h>
#include "EBallHelper.h"

EBallHelper::~EBallHelper() {
    if(tmpdata) free(tmpdata);
    if(virtureCueBall) free((void*)virtureCueBall);
    virtureCueBall = 0;
    size_data = 0;
}

EBallHelper::EBallHelper() {
    size_data = 500;
    tmpdata = (char*)malloc(size_data);
    virtureCueBall_size = (BallSize+(5* sizeof(u_long)));
    virtureCueBall = (u_long)malloc(virtureCueBall_size);
    memset((void*)virtureCueBall,0,virtureCueBall_size);
    LOGE("EBallHelper");
    pthread_t th[10];
    pthread_create(&th[0], 0, workerThread, (void *) this);
}

void *EBallHelper::workerThread(void *MyClase) {
    EBallHelper * point = (EBallHelper *)MyClase;
    int *  resout;
    point->handleandroid = 0;
    while(!point->handleandroid)
    {
        sleep(1);
        if(!point->handleandroid) point->handleandroid = yp_dlopen("libgame-BPM-GooglePlay-Gold-Release-Module-");
    }
    LOGE("workerThread get handleandroid");
    point->init_dataBase();
    return 0;
}

void EBallHelper::init_dataBase() {
    unsigned char *pCode = 0;
    inited = false;
    if(!handleandroid)
        return;
    ball_Radius = 3.800475;
#if defined(__LP64__)
    pCode = (unsigned char *)(handleandroid->base + 0x2A8BE50);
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

    if(memcmp(pCode, ByteCode8, sizeof(ByteCode8)) == 0)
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
    // todo
#endif
    return;
}


