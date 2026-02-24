package com.ems.enums;

public enum LeaveStatus {
	/*
	 * PENDING: Leave request submitted but not yet reviewed
	 */
	PENDING,
	/*
	 * APPROVED: Leave request approved by manager/admin
	 */
	APPROVED,
	/*
	 * REJECTED: Leave request rejected by manager/admin
	 */
	REJECTED,
	/*
	 * CANCELLED: Leave request cancelled by employee/admin
	 */
	CANCELLED

}
