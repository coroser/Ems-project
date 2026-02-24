package com.ems.enums;

public enum AttendanceStatus {
	/*
	 * PRESENT: employee checked-in and is present
	 */
	PRESENT,
	/*
	 * ABSENT: Employee did not check in
	 */
	ABSENT,
	/*
	 * Employee worked half day
	 */
	HALF_DAY,
	/*
	 * ON_LEAVE: Employee is on approved leave
	 */
	ON_LEAVE,
	/*
	 * WEEKEND: Day is a weekend (saturday/sunday)
	 */
	WEEKEND,
	/*
	 * HOLIDAY: Day is a public holiday
	 */
	HOLIDAY

}
