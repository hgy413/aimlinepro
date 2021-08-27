package com.lj.aimlinelz.datamgr;

public class NoRecordData32 {
    public String strVersion = "5.5.1";
    public String soname = "-2445.so";
    public String ByteCode = "0x24,0x00,0xDD,0xE5,0x01,0x00,0x10,0xE3,0x01,0x00,0x00,0x0A,0x2C,0x00,0x9D,0xE5";//5.5.1 2445
    public int GameManager_add_offs = 0x3386F80;
    public int Get_Global_Class_func = 0x20A0F88;
    public int get_class_Func = 0x20A3A04;
    public int mVisualCue_off = 0x248;
    public int visualGuide_off = 0x1F0;
    //Update_visualGuide    = 0x1C9B66C;
    public int isNoMoving_off = 0x20;
    public int aimAngle_off = 0x18;
    //update_visualGuide    = 0x1C9BF68;
    public int visualGuide_Table_off = 0x0; //有修正
    public int virtureCueBall_off = 0x4;
    public int isKindOfClass_off = 0x22;
    public int visualGuide_currtype_off = 0x10; //修正
    //GetKeyOff_call 0x1c9c5c8
    public int key_off = 0x2D58804;
    //j_getyph 0x20a3a04
    //getyph   = 0xD;
    public long proportion_off = 0x102572EB8L;
    //str_datBase 0x316d88c
    public int class_str_data_off = 0x316D948;
    public int isKindOfClass_str_data_off = 0x316D8F0;
    public int CUE_Fource_data_off = 0x34A2E8C;
    public int CueBall_mov_line_off = 0x98;
    public int BallALinePos_off = 0xB8;//修正
    public int BallBLinePos_off = 0xD8;//修正
    public int Table_tableBounds_off = 0x238;
    public int Table_visualTableOrigin_off = 0x27C;
    public int Table_Balls_off = 0x20C;
    public int Ball_position_off = 0x20;
    public int Ball_Velocity_off = 0x30;
    public int Ball_Type = 0x7C;
    public int Ball_State = 0x80;
    public int BallBallCollision_ballB_off = 0x1C;
    public int Collision_time_off = 0x8;
    //virtualSize    = 0x1EAFB18;
    public int GL_width_off = 0x31FE808;
    public int GL_height_off = 0x31FE80C;
    public int CUE_PROPERTIES_ACCURACY_data_off = 0x3439AA0;
    public int GameRuning_off = 0x34D4E94;
    public int indexOfObject_func_off = 0x20B1FAC;
    public int count_func_off = 0x20B1750;
    public int objectAtIndex_func_off = 0x20B1760;

    //修正
    public int findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x1B43398;
    public int getCueBall_func_off = 0x1B40984;
}
