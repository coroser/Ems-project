package com.ems.enums;

public enum RoleType {

	/*
	 * ADMIN: Full System access, Can manage all users
	 */
	ROLE_ADMIN,
	 /*
	  * HR : Can manage employees, departments, can view all leaves and attendance
	  */
	ROLE_HR,
	/*
	 * MANAGER: Can view department employees, approve/reject leaves for their department
	 */
	ROLE_MANAGER,
	/*
	 * EMPLOYEE: Basic access , can view own profile , apply for leave, mark attendance
	 */
	ROLE_EMPLOYEE
}
