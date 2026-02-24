package com.ems.entity;

import java.time.LocalDateTime;

import org.apache.coyote.http11.filters.VoidInputFilter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.TrueFalseConverter;

import com.ems.enums.LeaveType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "leave_balances")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id", unique = true, nullable = false)
	private Employee employee;
	
	@Column(nullable = false)
	private Integer totalAnnualLeave = 20;
	
	@Column(nullable = false)
	private Integer usedAnnualLeave = 0;
	
	@Column(nullable = false)
	private Integer remainingAnnualLeave = 20;
	
	@Column(nullable = false)
	private Integer totalSickLeave = 10;
	
	@Column(nullable = false)
	private Integer usedSickLeave = 0;
	
	@Column(nullable = false)
	private Integer remainingSickLeave = 10;
	
	@Column(nullable = false)
	private Integer totalCasualLeave = 10;
	
	@Column(nullable = false)
	private Integer usedCasualLeave = 0;
	
	@Column(nullable = false)
	private Integer remainingCasualLeave = 10;
	
	@Column(nullable = false)
	private Integer year;
	
	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private LocalDateTime updatedAt;
	
	@PrePersist
	public void initializeBalance() {
		if(year == null) 
		{
			this.year = LocalDateTime.now().getYear();
		}
	}
	
	public void deductLeave(LeaveType leaveType, int days) {
		switch(leaveType) {
		case ANNUAL_LEAVE:
			this.usedAnnualLeave += days;
			this.remainingAnnualLeave = this.totalAnnualLeave - this.usedAnnualLeave;
			break;
		case SICK_LEAVE:
			this.usedSickLeave += days;
			this.remainingSickLeave = this.totalSickLeave - this.usedSickLeave;
			break;
		case CASUAL_LEAVE:
			this.usedCasualLeave += days;
			this.remainingCasualLeave = this.totalCasualLeave - this.usedCasualLeave;
		case UNPAID_LEAVE:
			break;
		}
	}
	
	public void restoreLeave(LeaveType leaveType, int days)
	{
		switch(leaveType) {
		case ANNUAL_LEAVE:
			this.usedAnnualLeave = Math.max(0, this.usedAnnualLeave - days);
			this.remainingAnnualLeave = this.totalAnnualLeave - this.usedAnnualLeave;
			break;
		case SICK_LEAVE:
			this.usedSickLeave = Math.max(0, this.usedSickLeave - days);
			this.remainingSickLeave = this.totalSickLeave - this.usedSickLeave;
			break;
		case CASUAL_LEAVE:
			this.usedSickLeave = Math.max(0, this.usedCasualLeave - days);
			this.remainingCasualLeave = this.totalCasualLeave - this.usedCasualLeave;
			break;
		case UNPAID_LEAVE:
			break;
		}
	}
	
	public boolean hasSufficientBalance(LeaveType leaveType, int days) {
	
		switch(leaveType) {
		case ANNUAL_LEAVE:
			return this.remainingAnnualLeave >= days;
		case SICK_LEAVE:
			return this.remainingSickLeave >= days;
		case CASUAL_LEAVE:
			return this.remainingCasualLeave >= days;
		case UNPAID_LEAVE:
			return true;
		default:
			return false;
		}
	}
}
