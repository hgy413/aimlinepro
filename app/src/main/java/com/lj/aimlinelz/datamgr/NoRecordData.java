package com.lj.aimlinelz.datamgr;

public class NoRecordData {
    public String strVersion = "5.5.5";
    public String soname = "-2491.so";
    public String ByteCode = "0x42,0xD7,0x00,0x90,0x42,0xA0,0x02,0x91,0x03,0x00,0x00,0x14,0x42,0xD7,0x00,0x90";//5.5.5 2491
    public int GameManager_add_offs = 0x4B6F1D8;
    public int Get_Global_Class_func = 0x3016230;
    public int get_class_Func = 0x3018BA4;
    public int mVisualCue_off = 0x3F0;
    public int visualGuide_off = 0x368;

    //Update_visualGuide    = 0x32F8048;
    public int isNoMoving_off = 0x30;
    public int aimAngle_off = 0x28;
    //update_visualGuide    = 0x32F8C98;
    public int visualGuide_Table_off = 0x0;
    public int virtureCueBall_off = 0x8;
    public int isKindOfClass_off = 0x32;
    public int visualGuide_currtype_off = 0x20;

    // todo
    public int key_off = 0x4D55590;
    public int proportion_off = 0x4DAB9F8;

    public int class_str_data_off = 0x479EDA0;
    public int isKindOfClass_str_data_off = 0x479ED90;
    public int CUE_Fource_data_off = 0x4D046A0;

    public int CueBall_mov_line_off = 0xB0;
    public int BallALinePos_off = 0xD0;
    public int BallBLinePos_off = 0xF0;

    public int Table_tableBounds_off = 0x3F8;
    public int Table_visualTableOrigin_off = 0x440;
    public int Table_Balls_off = 0x3A0;
    public int Ball_position_off = 0x20;
    public int Ball_Velocity_off = 0x30;
    public int Ball_Type = 0x98;
    public int Ball_State = 0x9C;
    public int BallBallCollision_ballB_off = 0x20;
    public int Collision_time_off = 0x8;
    public int GL_width_off = 0x48BE1B8 + 0x18;
    public int GL_height_off = 0x48BE1B8 + 0x20;

    public int CUE_PROPERTIES_ACCURACY_data_off = 0x4C5D868;
    public int GameRuning_off = 0x4D5EE60;
    public int indexOfObject_func_off = 0x3026ACC;
    public int count_func_off = 0x3026200;
    public int objectAtIndex_func_off = 0x3026210;

    public int findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x2B4CA44;
    public int getCueBall_func_off = 0x2B4A4CC;
}
