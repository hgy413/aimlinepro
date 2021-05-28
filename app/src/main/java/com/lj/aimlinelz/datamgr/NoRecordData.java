package com.lj.aimlinelz.datamgr;

public class NoRecordData {
    public String strVersion = "5.4.2";
    public String soname = "-2419.so";
    public String ByteCode = "0xE8,0x00,0x08,0x36,0x88,0x22,0x40,0xB9,0x69,0x32,0x40,0xB9,0x08,0x01,0x1F,0x32";//5.2.3 2342
    public int GameManager_add_offs = 0x53AD078;
    public int Get_Global_Class_func = 0x3692C10;
    public int get_class_Func = 0x3695580;
    public int mVisualCue_off = 0x488;
    public int visualGuide_off = 0x3F8;
    //Update_visualGuide    = 0x32CEDAC;
    public int isNoMoving_off = 0x30;
    public int aimAngle_off = 0x28;
    //update_visualGuide    = 0x32CF9F8;
    public int visualGuide_Table_off = 0x0;
    public int virtureCueBall_off = 0x8;
    public int isKindOfClass_off = 0x32;
    public int visualGuide_currtype_off = 0x20;
    //update_visualGuide    = 0x32CF9F8;
//GetKeyOff_call 0x32cff04
    public int key_off = 0x4ED3298;
    //j_getyph 0x3695580
//getyph   = 0x95;
    public int proportion_off = 0x4586308;
    //str_datBase 0x4ed3298
    public int class_str_data_off = 0x4ED3388;
    public int isKindOfClass_str_data_off = 0x4ED32E8;
    public int CUE_Fource_data_off = 0x562E110;
    public int CueBall_mov_line_off = 0xB0;
    public int BallALinePos_off = 0xD0;//0xd0 =  CueBall_mov_line_off+0x20
    public int BallBLinePos_off = 0xF0;//0xf0 = BallALinePos_off+0x20

    public int Table_tableBounds_off = 0x490;
    public int Table_visualTableOrigin_off = 0x4D8;
    public int Table_Balls_off = 0x438;
    public int Ball_position_off = 0x20;
    public int Ball_Velocity_off = 0x30;
    public int Ball_Type = 0x98;
    public int Ball_State = 0x9C;
    public int BallBallCollision_ballB_off = 0x20;
    public int Collision_time_off = 0x8;
    //virtualSize    = 0x34C1F54;
    public int GL_width_off = 0x5052C18 + 0x18;
    public int GL_height_off = 0x5052C18 + 0x20;
    public int CUE_PROPERTIES_ACCURACY_data_off = 0x5526170;
    public int GameRuning_off = 0x56DA8E8;
    public int indexOfObject_func_off = 0x36A348C;
    public int count_func_off = 0x36A2BD8;
    public int objectAtIndex_func_off = 0x36A2BE8;

    ////修正
    public int findFirstCollisionBall_timeSliceFraction_playSound_func_off = 0x31A27F0;
    public int getCueBall_func_off = 0x31A0278;
}
