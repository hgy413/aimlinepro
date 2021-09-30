package com.lj.aimlinelz.datamgr;

public class NoRecordData32 {
    public String strVersion = "5.5.5";
    public String soname = "-2491.so";
    public String ByteCode = "0x28,0x00,0x8D,0xE5,0x24,0x00,0x8D,0xE2,0x1C,0x90,0x8D,0xE5,0x20,0x90,0x8D,0xE5";//5.5.5 2491
    public int GameManager_add_offs = 0x31CA438;
    public int Get_Global_Class_func = 0x1EFA618;
    public int get_class_Func = 0x1EFD098;

    public int mVisualCue_off = 0x2B0;
    public int visualGuide_off = 0x258;
    //Update_visualGuide    = 0x1DF1054;
    public int isNoMoving_off = 0x20;
    public int aimAngle_off = 0x18;
    //update_visualGuide    = 0x1DF1E6C;
    public int visualGuide_Table_off = 0x0;
    public int virtureCueBall_off = 0x4;
    public int isKindOfClass_off = 0x22;
    public int visualGuide_currtype_off = 0x10;

    public int key_off = 0x32C34DC;
    public int proportion_off = 0x32EF914;

    public int class_str_data_off = 0x2FBAC08;
    public int isKindOfClass_str_data_off = 0x2FBAB98;
    public int CUE_Fource_data_off = 0x329A2C0;

    public int CueBall_mov_line_off = 0x98;
    public int BallALinePos_off = 0xB8;
    public int BallBLinePos_off = 0xD8;

    public int Table_tableBounds_off = 0x2A0;
    public int Table_visualTableOrigin_off = 0x2E4;
    public int Table_Balls_off = 0x274;
    public int Ball_position_off = 0x20;
    public int Ball_Velocity_off = 0x30;
    public int Ball_Type = 0x7C;
    public int Ball_State = 0x80;
    public int BallBallCollision_ballB_off = 0x1C;
    public int Collision_time_off = 0x8;

    //virtualSize    = 0x2020E28;
    public int GL_width_off    = 0x304C358;
    public int GL_height_off    = 0x304C35C;
    public int CUE_PROPERTIES_ACCURACY_data_off = 0x3244C80;
    public int GameRuning_off = 0x32C82D4;
    public int indexOfObject_func_off    = 0x1F0B628;
    public int count_func_off    = 0x1F0ADCC;
    public int objectAtIndex_func_off    = 0x1F0ADDC;

    //修正
    public int findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x199C338;
    public int getCueBall_func_off = 0x19998FC;
}
