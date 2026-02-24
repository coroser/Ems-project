package com.ems.entity;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.function.LongFunction;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.ems.enums.AttendanceStatus;
import com.ems.enums.LeaveStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "attendance",
uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id","date"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id", nullable = false)
	private Employee employee;
	
	@Column(nullable = false)
	private LocalDate date;
	
	private LocalTime checkInTime;
	
	private LocalTime checkOutTime;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AttendanceStatus status;
	
	private Long workingMinutes;
	
	@Column(length = 500)
	private String remarks;
	
	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(nullable = false)
	private LocalDateTime updatedAt;
	
	@PrePersist
	@PreUpdate
	public void calculateWorkingMinutes() {
		if(checkInTime != null && checkOutTime != null)
		{
			Duration duration = Duration.between(checkInTime, checkOutTime);
			this.workingMinutes = duration.toMinutes();
		}
	}
	
	public String getFormattedWorkingHours() {
		if(workingMinutes == null)
		{
			return "0h 0m";
				
		}
		long hours = workingMinutes/60;
		long minutes = workingMinutes%60;
		return hours+"h "+minutes+"m";
	}
	
	public boolean isPresent() {
		return this.status == AttendanceStatus.PRESENT;
	}
}
