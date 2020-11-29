####################################################
#Created by WYP on 2019/10/23
####################################################
g_BaseModuleAddress	= idaapi.get_imagebase()
Data_size = 8;
def FindBinary(eg, flag, bstr):
	return idc.find_binary(eg, flag, bstr)
	
def DfirstB(pData):
	return ida_xref.get_first_dref_to(pData)
	
def MakeComm(ea, cmt):
	return idc.set_cmt(ea, cmt, 0)
	
def GetMarkedPos(num):
	return idc.get_bookmark(num)
	
def MarkPosition(eg,a1,a2,a3,a4,name):
	return idc.put_bookmark(eg,a1,a2,a3,a4,name)
	
def MakeName(ea, name):
	return idc.set_name(ea, name, SN_CHECK)

def DnextB(pData,pXref):
	return ida_xref.get_next_dref_to(pData,pXref)

def FindCode(eg,a1):
	return ida_search.find_code(eg,a1)
	
def Byte(eg):
	return ida_bytes.get_wide_byte(eg)
	
def Dword(eg):
	return ida_bytes.get_wide_dword(eg)
	
def Qword(eg):
	return idc.get_qword(eg)
	
def FindText(eg,_type,ea,ea2,string_):
	return idc.find_text(eg, _type, ea, ea2,  string_)
	
def GetFunctionAttr(eg,_type):
	return idc.get_func_attr(eg, _type)

def LocByName(_string):
	return idc.get_name_ea_simple(_string)
	
def GetMarkSize():
	num = 1
	while GetMarkedPos(num) != BADADDR :
		num += 1
	num -= 1
	#ida_kernwin.msg("num:%X\n" % (num))
	return num
def MakeMark(eg, data , name ):
	if eg != 0:
		MakeComm(eg, name)
		nMarked = GetMarkSize()
		MarkPosition(eg,0,0,0,nMarked+1,name)
	if data != 0 :
		data = data%0x100000000
		MakeName(data, name)
	return 1
def MYByte_s(eg):
	eg = Byte(eg)
	if(eg>=0x80):#
		return 0x100000000 - (0x100-eg)
	else:
		return eg
def OutPutCall(CallAdd, discript):#
	i = 1;
	CallAdd=CallAdd+4
	ida_kernwin.msg("%s=" % discript)
	for i in range(4, 20):
		ida_kernwin.msg("0x%X ," % MYByte_s(CallAdd))
		CallAdd=CallAdd+1
	ida_kernwin.msg("\n")
	return 1
def CodeHeadFindBinary(eg,flag,bstr):
	pData = 0
	pXref = eg
	pXref = FindBinary(pXref, flag, bstr)
	pData = FindCode(pXref+1,0x0)
	while ((pXref != pData) & (pXref != BADADDR)):
		if (flag == SEARCH_DOWN):
			pXref= pXref+1
		if (flag == SEARCH_UP):
			pXref= pXref-1
		pXref = FindBinary(pXref, flag, bstr)
		pData = FindCode(pXref+1,0x0)
	return pData
def  formatoutput(bstr,eg):
	ida_kernwin.msg("<Addr name=\"%s\">0x%X</Addr>\n"%(bstr,eg))
	return 0

def MYWord_s(eg):
	eg = Word(eg)
	if(eg>=0x8000):#
		return 0x100000000 - (0x10000-eg)
	else:
		return eg
def  fix_rodata(start_eg, end_eg):
	stradd = end_eg
	while(stradd < end_eg):
		if(True == create_strlit(stradd,BADADDR)):
			str_len = len(get_strlit_contents(stradd))
			stradd = stradd - 1
		stradd = stradd -1
	return 
def  FindGameManager():
	global g_DataOffset
	global g_BaseModuleAddress
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "72 65 6C 65 61 73 65 53 68 61 72 65 64 47 61 6D 65 4D 61 6E 61 67 65 72 00") #releaseSharedGameManager
	pXref = DfirstB(pData)
	pData2 = 1;
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_UP, 0, 0,  "\"sharedGameManager\"")
		pData2 = pData2 + Data_size * 2
		pData2 = Qword(pData2)
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "@PAGE")
		pData3 = get_operand_value(pData2,1)
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "@PAGEOFF")
		pData4 = get_operand_value(pData2,1)
		GameManager_add_offs = pData3 + pData4
		ida_kernwin.msg("GameManager_add_offs = 0x%X;\n" % GameManager_add_offs)
		#MakeMark(pData2,GameManager_add_offs,"GameManager_add_offs")
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "BL ")
		Get_Global_Class = get_operand_value(pData2,0)
		#MakeMark(pData2,Get_Global_Class,"Get_Global_Class_func")
		ida_kernwin.msg("*(u_long*)(&Get_Global_Class_func) = (u_long)(handleandroid->base + 0x%X);\n" % Get_Global_Class)
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "BL ")
		get_class_Func = get_operand_value(pData2,0)
		#MakeMark(pData2,get_class_Func,"get_class_Func")
		ida_kernwin.msg("*(u_long*)(&get_class_Func) = (u_long)(handleandroid->base + 0x%X);\n" % get_class_Func)
	return 0
def  FindmVisualCue():
	global g_DataOffset
	global g_BaseModuleAddress
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "6D 4F 70 70 6F 6E 65 6E 74 43 6C 61 73 73 69 66 69 63 61 74 69 6F 6E 42 61 63 6B 75 70 00") #mOpponentClassificationBackup
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"mVisualCue\"")
		mVisualCue_off = Qword(pData2 + Data_size * 2)
		ida_kernwin.msg("mVisualCue_off    = 0x%X; \n" % mVisualCue_off)
		#MakeMark(pData2 + Data_size * 2,0,"mVisualCue_off")
	return 0
def  FindmVisualGuide():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "5F 74 6F 75 63 68 65 73 57 69 74 68 30 41 6E 67 6C 65 44 69 73 74 61 6E 63 65 00") #_touchesWith0AngleDistance
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_UP, 0, 0,  "\"mVisualGuide\"")
		visualGuide_off = Qword(pData2 + Data_size * 2)
		ida_kernwin.msg("visualGuide_off    = 0x%X; \n" % visualGuide_off)
		#MakeMark(pData2 + Data_size * 2,0,"visualGuide_off")
	return 0
def FindCueBallData():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "63 75 65 42 61 6C 6C 50 6F 73 69 74 69 6F 6E 46 69 6E 69 73 68 65 64 41 6E 69 6D 61 74 69 6F 6E 43 61 6C 6C 62 61 63 6B 3A 00") #cueBallPositionFinishedAnimationCallback:
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		cueBallPositionFinishedAnimationCallback = Qword(pXref + Data_size * 2)
		pData2 = FindText(cueBallPositionFinishedAnimationCallback, SEARCH_DOWN, 0, 0,  "BLR")
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "BL")
		Update_visualGuide = get_operand_value(pData2,0)
		#MakeMark(pData2,Update_visualGuide,"Update_visualGuide")
		ida_kernwin.msg("//Update_visualGuide    = 0x%X; \n" % Update_visualGuide)
		pData3 = FindText(Update_visualGuide, SEARCH_DOWN, 0, 0,  "LDRB")
		isNoMoving_off = get_operand_value(pData3,1)
		ida_kernwin.msg("isNoMoving_off    = 0x%X; \n" % isNoMoving_off)
		#MakeMark(pData3,0,"isNoMoving_off")
		pData3 = FindText(Update_visualGuide, SEARCH_DOWN, 0, 0,  " LDR ")
		aimAngle_off = get_operand_value(pData3,1)
		#MakeMark(pData3,0,"aimAngle_off")
		ida_kernwin.msg("aimAngle_off    = 0x%X; \n" % aimAngle_off)
		pData2 = FindText(FindCode(Update_visualGuide+1,0x1), SEARCH_DOWN, 0, 0,  "BL")
		update_visualGuide = get_operand_value(pData2,0)
		#MakeMark(pData2,update_visualGuide,"update_visualGuide")
		ida_kernwin.msg("//update_visualGuide    = 0x%X; \n" % update_visualGuide)
		pData2 = FindText(update_visualGuide, SEARCH_DOWN, 0, 0,  "BLR")
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "LDP")
		visualGuide_Table_off = get_operand_value(pData2,2)
		#MakeMark(pData2,0,"visualGuide_Table_off")
		ida_kernwin.msg("visualGuide_Table_off    = 0x%X; \n" % visualGuide_Table_off)
		#pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "VSTR")
		#pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "VSTR")
		#pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "LDR")
		virtureCueBall_off =visualGuide_Table_off +8 # get_operand_value(pData2,1)
		#MakeMark(pData2,0,"virtureCueBall_off")
		ida_kernwin.msg("virtureCueBall_off    = 0x%X; \n" % virtureCueBall_off)
		
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "#0xFF")
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "STRB")
		isKindOfClass_off = get_operand_value(pData2,1)
		#MakeMark(pData2,0,"isKindOfClass_off")
		ida_kernwin.msg("isKindOfClass_off    = 0x%X; \n" % isKindOfClass_off)
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "CSET")
		pData2 = FindText(pData2, SEARCH_UP, 0, 0,  "LDR")
		visualGuide_currtype_off = get_operand_value(pData2,1)
		#MakeMark(pData2,0,"visualGuide_currtype_off")
		ida_kernwin.msg("visualGuide_currtype_off    = 0x%X; \n" % visualGuide_currtype_off)
		ida_kernwin.msg("//update_visualGuide    = 0x%X; \n" % update_visualGuide)
		pData2 = FindText(update_visualGuide, SEARCH_DOWN, 0, 0,  "TBNZ")
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "BL")
		GetKeyOff_call = get_operand_value(pData2,0)
		ida_kernwin.msg("//GetKeyOff_call 0x%x\n" % GetKeyOff_call)
		pData4 = FindText(GetKeyOff_call, SEARCH_DOWN, 0, 0,  "@PAGE")
		pData3 = FindText(GetKeyOff_call, SEARCH_DOWN, 0, 0,  "@PAGEOFF")
		#MakeMark(pData4,0,"key_off")
		key_off = get_operand_value(pData3,2)+get_operand_value(pData4,1)
		ida_kernwin.msg("key_off    = 0x%X; \n" % key_off)
		
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "B.NE")
		pData2 = FindText(pData2, SEARCH_DOWN, 0, 0,  "BL")
		j_getyph = get_operand_value(pData2,0)
		ida_kernwin.msg("//j_getyph 0x%x\n" % j_getyph)
		#pData3 = FindText(j_getyph, SEARCH_DOWN, 0, 0,  "B ")
		getyph = get_operand_value(j_getyph,0)
		ida_kernwin.msg("//getyph   = 0x%X; \n" % getyph)
		pData7 = FindText(getyph, SEARCH_DOWN, 0, 0,  "@PAGE")
		pData8 = FindText(pData7, SEARCH_DOWN, 0, 0,  "@PAGEOFF")
		proportion_off = get_operand_value(pData7,1)+get_operand_value(pData8,1)
		#MakeMark(pData8,0,"proportion_off")
		ida_kernwin.msg("proportion_off    = 0x%X; \n" % proportion_off)
		
		###CUE_Fource_data_off
		pData2 = FindText(update_visualGuide, SEARCH_DOWN, 0, 0,  "@PAGE")
		pageadd = pData2
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "@PAGEOFF")
		strdatabase = get_operand_value(pageadd,1)
		str_dat = strdatabase+get_operand_value(pData2,2)
		ida_kernwin.msg("//str_datBase 0x%x\n" % str_dat)
		class_str_data_off = FindText(str_dat, SEARCH_DOWN, 0, 0,  "\"class\"")
		ida_kernwin.msg("class_str_data_off = 0x%X;\n" % class_str_data_off)
		isKindOfClass_str_data_off = FindText(str_dat, SEARCH_DOWN, 0, 0,  "\"isKindOfClass:\"")
		ida_kernwin.msg("isKindOfClass_str_data_off = 0x%X;\n" % isKindOfClass_str_data_off)
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "@PAGEOFF]")
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "@PAGEOFF]")
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  "@PAGEOFF]")
		pData3 = get_operand_value(pData2,1)
		pData2 = FindText(FindCode(pData2-1,0x0), SEARCH_UP, 0, 0,  "@PAGE")
		CUE_Fource_data_off = pData3+get_operand_value(pData2,1)
		#MakeMark(pData2,CUE_Fource_data_off,"CUE_Fource_data_off")
		ida_kernwin.msg("CUE_Fource_data_off    = 0x%X; \n" % CUE_Fource_data_off)
		
		#CueBall_mov_line_off = 0x80;
    #BallALinePos_off  = 0xA0;
    #BallBLinePos_off  = 0xC0;

		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  " B ")
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  " STP ")
		CueBall_mov_line_off = get_operand_value(pData2,2)
		#MakeMark(pData2,0,"CueBall_mov_line_off")
		ida_kernwin.msg("CueBall_mov_line_off = 0x%X;\n" % CueBall_mov_line_off)
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  " STP ")
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  " STP ")
		BallALinePos_off = get_operand_value(pData2,2)
		#MakeMark(pData2,0,"BallALinePos_off")
		ida_kernwin.msg("BallALinePos_off  = 0x%X;\n" % BallALinePos_off)
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  " STP ")
		pData2 = FindText(FindCode(pData2+1,0x1), SEARCH_DOWN, 0, 0,  " STP ")
		BallBLinePos_off = get_operand_value(pData2,2)
		#MakeMark(pData2,0,"BallBLinePos_off")
		ida_kernwin.msg("BallBLinePos_off  = 0x%X;\n" % BallBLinePos_off)
		#ida_kernwin.msg("pData2 0x%x\n" % pData2)
	return 0
def FindTableData():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "6D 54 61 62 6C 65 50 72 6F 70  65 72 74 69 65 73 00") #mTableProperties
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"mTableCollisionBounds\"")
		Table_tableBounds_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"Table_tableBounds_off")
		ida_kernwin.msg("Table_tableBounds_off    = 0x%X; \n" % Table_tableBounds_off)
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"mVisualTableOrigin\"")
		Table_visualTableOrigin_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"Table_visualTableOrigin_off")
		ida_kernwin.msg("Table_visualTableOrigin_off    = 0x%X; \n" % Table_visualTableOrigin_off)  
		
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"mBalls\"")
		Table_Balls_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"Table_Balls_off")
		ida_kernwin.msg("Table_Balls_off    = 0x%X; \n" % Table_Balls_off) 
		
		#ida_kernwin.msg("pData2 0x%x\n" % pData2)
	return 0
def FindTableFuncData():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "66 69 6E 64 46 69 72 73 74 43 6F 6C 6C 69 73 69 6F 6E 42 61 6C 6C 3A 74 69 6D 65 53 6C 69 63 65 46 72 61 63 74 69 6F 6E 3A 70 6C 61 79 53 6F 75 6E 64 3A 00 66") #findFirstCollisionBall:timeSliceFraction:playSound:
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = pXref
		findFirstCollisionBall_timeSliceFraction_playSound_func_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"findFirstCollisionBall_timeSliceFraction_playSound_func_off")
		ida_kernwin.msg("findFirstCollisionBall_timeSliceFraction_playSound_func_off    = 0x%X; \n" % findFirstCollisionBall_timeSliceFraction_playSound_func_off)
		pData2 = FindText(pXref, SEARCH_UP, 0, 0,  "\"getCueBall\"")
		getCueBall_func_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"getCueBall_func_off")
		ida_kernwin.msg("getCueBall_func_off    = 0x%X; \n" % getCueBall_func_off)
	return 0
def FindBallData():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "5F 68 69 67 68 6C 69 67 68 74 53 74 65 61 64 79 41 63 74 69 76 61 74 65 64 00") #highlightSteadyActivated
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_UP, 0, 0,  "\"position\"")
		Ball_position_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"Ball_position_off")
		ida_kernwin.msg("Ball_position_off    = 0x%X; \n" % Ball_position_off)
		pData2 = FindText(pXref, SEARCH_UP, 0, 0,  "\"velocity\"")
		Ball_Velocity_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"Ball_position_off")
		ida_kernwin.msg("Ball_Velocity_off    = 0x%X; \n" % Ball_Velocity_off)
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"classification\"")
		Ball_Type = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2 + Data_size * 2,0,"Ball_Type")
		ida_kernwin.msg("Ball_Type    = 0x%X; \n" % Ball_Type)
		
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"state\"")
		Ball_State = Dword(pData2 + Data_size * 2)
		MakeMark(pData2 + Data_size * 2,0,"Ball_State")
		ida_kernwin.msg("Ball_State    = 0x%X; \n" % Ball_State)
		#ida_kernwin.msg("pData2 0x%x\n" % pData2)
	return 0
def FindBallBallCollisionData():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "6D 42 61 6C 6C 42 00") #mBallB
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = pXref + Data_size * 2
		BallBallCollision_ballB_off = Qword(pData2)
		#MakeMark(pData2,0,"BallBallCollision_ballB_off")
		ida_kernwin.msg("BallBallCollision_ballB_off    = 0x%X; \n" % BallBallCollision_ballB_off)
		#ida_kernwin.msg("pData2 0x%x\n" % pData2)
	return 0
def FindCollisionData():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "6D 46 6F 72 63 65 00") #mForce
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_UP, 0, 0,  "\"mTime\"")
		Collision_time_off = Qword(pData2 + Data_size * 2)
		#MakeMark(pData2,0,"Collision_time_off")
		ida_kernwin.msg("Collision_time_off    = 0x%X; \n" % Collision_time_off)
		#ida_kernwin.msg("pData2 0x%x\n" % pData2)
	return 0
def FindCCGLView():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "69 6E 69 74 57 69 74 68 46 72 61 6D 65 3A 70 69 78 65 6C 46 6F 72 6D 61 74 3A 64 65 70 74 68 46 6F 72 6D 61 74 3A 70 72 65 73 65 72 76 65 42 61 63 6B 62 75 66 66 65 72 3A 73 68 61 72 65 67 72 6F 75 70 3A 6D 75 6C 74 69 53 61 6D 70 6C 69 6E 67 3A 6E 75 6D 62 65 72 4F 66 53 61 6D 70 6C 65 73 3A 00") #initWithFrame:pixelFormat:depthFormat:preserveBackbuffer:sharegroup:multiSampling:numberOfSamples:
	pXref = DfirstB(pData)
	if(pXref != BADADDR ):
		pData2 = FindText(pXref, SEARCH_DOWN, 0, 0,  "\"virtualSize\"")
		pData2 = pData2 + Data_size * 2
		virtualSize = Qword(pData2)
		ida_kernwin.msg("//virtualSize    = 0x%X; \n" % virtualSize)
		pData4 = FindText(virtualSize, SEARCH_DOWN, 0, 0,  "@PAGE")
		pData3 = get_operand_value(pData4,1)
	
		
		pData2 = FindText(virtualSize, SEARCH_DOWN, 0, 0,  "@PAGEOFF")
		DataBase = pData3 + get_operand_value(pData2,2)
		pData2 = FindText(virtualSize, SEARCH_DOWN, 0, 0,  " LDP ")
		pData3 = get_operand_value(pData2,2)
		
		GL_width_off = pData3 +DataBase
		GL_height_off = pData3 +DataBase+Data_size
		#MakeMark(pData2,GL_width_off,"GL_width_off")
		ida_kernwin.msg("GL_width_off    = 0x%X + 0x%X; \n" % (DataBase,pData3))
		ida_kernwin.msg("GL_height_off   = 0x%X + 0x%X; \n" % (DataBase,(pData3+Data_size)))
	return 0
def FindNSMutableArray_concrete():
	pData = FindBinary(g_BaseModuleAddress, SEARCH_DOWN, "4E 53 4D 75 74 61 62 6C 65 41 72 72 61 79 5F 63 6F 6E 63 72 65 74 65 00") #NSMutableArray_concrete
	pXref = DfirstB(pData)
	pData2 = 1;
	while(pXref != BADADDR ):
		if(idc.get_segm_name(pXref) == ".data"):
			break
		pXref = DnextB(pData,pXref)
		pData2 = (pXref - Data_size * 2)
	pXref = DfirstB(pData2)
	discript = (pXref + Data_size * 6)
	pDatax = Dword(discript + Data_size)
	
	pData2 = FindText(pDatax, SEARCH_DOWN, 0, 0,  "\"indexOfObject:\"")
	indexOfObject_func_off = Dword(pData2 + Data_size * 2)
	#MakeMark(pData2 + Data_size * 2,0,"indexOfObject_func_off")
	ida_kernwin.msg("indexOfObject_func_off    = 0x%X; \n" % indexOfObject_func_off)
	
	pData2 = FindText(pDatax, SEARCH_DOWN, 0, 0,  "\"count\"")
	count_func_off = Dword(pData2 + Data_size * 2)
	#MakeMark(pData2 + Data_size * 2,0,"count_func_off")
	ida_kernwin.msg("count_func_off    = 0x%X; \n" % count_func_off)
	
	pData2 = FindText(pDatax, SEARCH_DOWN, 0, 0,  "\"objectAtIndex:\"")
	objectAtIndex_func_off = Dword(pData2 + Data_size * 2)
	#MakeMark(pData2 + Data_size * 2,0,"objectAtIndex_func_off")
	ida_kernwin.msg("objectAtIndex_func_off    = 0x%X; \n" % objectAtIndex_func_off)
	
	return 0
def GetGameExport():
	ida_kernwin.msg("CUE_PROPERTIES_ACCURACY_data_off = 0x%X; \n" % LocByName("CUE_PROPERTIES_ACCURACY"))
	ida_kernwin.msg("GameRuning_off = 0x%X; \n" % LocByName("running"))
	return 0
def GetByteCode1(eg,size):
	ida_kernwin.msg("unsigned char ByteCode1[%d]  ={"%size)
	for index in range(size):
		ida_kernwin.msg("0x%02X," % Byte(eg + index))
	ida_kernwin.msg("};\n")
	return 0
def findrodata( segname):
	ea = get_first_seg()
	while(ea != BADADDR and idc.get_segm_name(ea) != segname):
		ea = get_next_seg(ea)
	return get_segm_start(ea),get_segm_end(ea)

#fix_rodata(findrodata(".rodata")[0],findrodata(".rodata")[1]) ##64 
FindGameManager()
FindmVisualCue()#needFix
FindmVisualGuide()
FindCueBallData()
FindTableData()
FindTableFuncData()
FindBallData()
FindBallBallCollisionData()
FindCollisionData()
FindCCGLView()
GetGameExport()
FindNSMutableArray_concrete()
GetByteCode1(0x2A8BE50,16)
