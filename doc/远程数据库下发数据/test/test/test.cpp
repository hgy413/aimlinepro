// test.cpp : 定义控制台应用程序的入口点。
//

#include <stdio.h>
#include <tchar.h>
#include <string>
using namespace std;
#include "cJSON.h"

typedef unsigned long  u_long;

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

string getJsonString(const char *string) {
	cJSON *cjson = cJSON_GetObjectItem(cJSONRootcustom, string);
	if (NULL != cjson) {
		if (cJSON_String == cjson->type) {
			return cjson->valuestring;
		}
	}
	return nullptr;
}

u_long GameManager_add_offs;
u_long Get_Global_Class_func;
u_long get_class_Func;
u_long mVisualCue_off;
u_long visualGuide_off;
//Update_visualGuide    = 0x3329E40;
u_long isNoMoving_off;
u_long aimAngle_off;
//update_visualGuide    = 0x332A680;
u_long visualGuide_Table_off;
u_long virtureCueBall_off;
u_long isKindOfClass_off;
u_long visualGuide_currtype_off;
//update_visualGuide    = 0x332A680;
//GetKeyOff_call 0x3588bdc
u_long key_off;
//j_getyph 0x341d858
//getyph   = 0x381DDD8;
u_long proportion_off;
//str_datBase 0x4eecaf8
u_long class_str_data_off;
u_long isKindOfClass_str_data_off;
u_long CUE_Fource_data_off;
u_long CueBall_mov_line_off;
u_long BallALinePos_off;
u_long BallBLinePos_off;
u_long Table_tableBounds_off;
u_long Table_visualTableOrigin_off;
u_long Table_Balls_off;
u_long findFirstCollisionBall_timeSliceFraction_playSound_func_off;
u_long getCueBall_func_off;
u_long Ball_position_off;
u_long Ball_Velocity_off;
u_long Ball_Type;
u_long Ball_State;
u_long BallBallCollision_ballB_off;
u_long Collision_time_off;
//virtualSize    = 0x34CCEF0;
u_long GL_width_off;
u_long GL_height_off;
u_long CUE_PROPERTIES_ACCURACY_data_off;
u_long GameRuning_off;
u_long indexOfObject_func_off;
u_long count_func_off;
u_long objectAtIndex_func_off;

void strReplace(string &strBase, string strSrc, string strDes)
{
	string::size_type pos = 0;
	string::size_type srcLen = strSrc.size();
	string::size_type desLen = strDes.size();
	pos=strBase.find(strSrc, pos); 
	while ((pos != string::npos))
	{
		strBase.replace(pos, srcLen, strDes);
		pos=strBase.find(strSrc, (pos+desLen));
	}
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

int _tmain(int argc, wchar_t* argv[])
{
	std::string strJson = "{\"BallALinePos_off\":184,\"BallBLinePos_off\":216,\"BallBallCollision_ballB_off\":32,\"Ball_State\":156,\"Ball_Type\":152,\"Ball_Velocity_off\":48,\"Ball_position_off\":32,\"ByteCode\":\"0x88, 0x1E, 0x40, 0xF9, 0xE9, 0x03, 0x00, 0x32, 0x69, 0x42, 0x00, 0x39, 0xFD, 0x7B, 0x42, 0xA9\",\"CUE_Fource_data_off\":90391200,\"CUE_PROPERTIES_ACCURACY_data_off\":89364224,\"Collision_time_off\":8,\"CueBall_mov_line_off\":152,\"GL_height_off\":84314664,\"GL_width_off\":84314656,\"GameManager_add_offs\":87843584,\"GameRuning_off\":91087144,\"Get_Global_Class_func\":57337596,\"Table_Balls_off\":1080,\"Table_tableBounds_off\":1168,\"Table_visualTableOrigin_off\":1248,\"aimAngle_off\":40,\"class_str_data_off\":82758664,\"count_func_off\":57403132,\"findFirstCollisionBall_timeSliceFraction_playSound_func_off\":52484508,\"getCueBall_func_off\":52475616,\"get_class_Func\":57348208,\"indexOfObject_func_off\":57405384,\"isKindOfClass_off\":50,\"isKindOfClass_str_data_off\":82758696,\"isNoMoving_off\":48,\"key_off\":91046824,\"mVisualCue_off\":1088,\"objectAtIndex_func_off\":57403148,\"proportion_off\":91513720,\"soname\":\"-2336.so\",\"strVersion\":\"5.2.2\",\"virtureCueBall_off\":8,\"visualGuide_Table_off\":0,\"visualGuide_currtype_off\":32,\"visualGuide_off\":1016}";
	cJSONRootcustom = cJSON_Parse(strJson.c_str());

	std::string soname = getJsonString("soname");
	// 使用替换把0x和逗号去掉
	std::string ByteCode = getJsonString("ByteCode");
	strReplace(ByteCode, "0x", "");
	strReplace(ByteCode, ",", "");
	strReplace(ByteCode, " ", "");
	unsigned char bits[16]  = {0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc,0xcc};
	hexStrToByte(ByteCode.c_str(), bits);


	// 这部分数据完全正确，已验证
	GameManager_add_offs = getJsonInt("GameManager_add_offs");
	Get_Global_Class_func = getJsonInt("Get_Global_Class_func");
	get_class_Func = getJsonInt("get_class_Func");
	mVisualCue_off = getJsonInt("mVisualCue_off");
	visualGuide_off = getJsonInt("visualGuide_off");
	//Update_visualGuide    = 0x3329E40;
	isNoMoving_off = getJsonInt("isNoMoving_off");
	aimAngle_off = getJsonInt("aimAngle_off");
	//update_visualGuide    = 0x332A680;
	visualGuide_Table_off = getJsonInt("visualGuide_Table_off");
	virtureCueBall_off = getJsonInt("virtureCueBall_off");
	isKindOfClass_off = getJsonInt("isKindOfClass_off");
	visualGuide_currtype_off = getJsonInt("visualGuide_currtype_off");
	//update_visualGuide    = 0x332A680;
	//GetKeyOff_call 0x3588bdc
	key_off = getJsonInt("key_off");
	//j_getyph 0x341d858
	//getyph   = 0x381DDD8;
	proportion_off = getJsonInt("proportion_off");
	//str_datBase 0x4eecaf8
	class_str_data_off = getJsonInt("class_str_data_off");
	isKindOfClass_str_data_off = getJsonInt("isKindOfClass_str_data_off");
	CUE_Fource_data_off = getJsonInt("CUE_Fource_data_off");
	CueBall_mov_line_off = getJsonInt("CueBall_mov_line_off");
	BallALinePos_off = getJsonInt("BallALinePos_off");
	BallBLinePos_off = getJsonInt("BallBLinePos_off");
	Table_tableBounds_off = getJsonInt("Table_tableBounds_off");
	Table_visualTableOrigin_off = getJsonInt("Table_visualTableOrigin_off");
	Table_Balls_off = getJsonInt("Table_Balls_off");
	findFirstCollisionBall_timeSliceFraction_playSound_func_off = getJsonInt("findFirstCollisionBall_timeSliceFraction_playSound_func_off");
	getCueBall_func_off = getJsonInt("getCueBall_func_off");
	Ball_position_off = getJsonInt("Ball_position_off");
	Ball_Velocity_off = getJsonInt("Ball_Velocity_off");
	Ball_Type = getJsonInt("Ball_Type");
	Ball_State = getJsonInt("Ball_State");
	BallBallCollision_ballB_off = getJsonInt("BallBallCollision_ballB_off");
	Collision_time_off = getJsonInt("Collision_time_off");
	//virtualSize    = 0x34CCEF0;
	GL_width_off = getJsonInt("GL_width_off");
	GL_height_off = getJsonInt("GL_height_off");
	CUE_PROPERTIES_ACCURACY_data_off = getJsonInt("CUE_PROPERTIES_ACCURACY_data_off");
	GameRuning_off = getJsonInt("GameRuning_off");
	indexOfObject_func_off = getJsonInt("indexOfObject_func_off");
	count_func_off = getJsonInt("count_func_off");
	objectAtIndex_func_off = getJsonInt("objectAtIndex_func_off");




	return 0;
}



