package com.ems.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.ArrayList;
import com.ems.enums.Gender;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, unique = true, length = 20)
	private String employeeId;
	
	@Column(nullable = false, length = 50)
	private String firstName;
	
	@Column(nullable = false, length = 50)
	private String lastName;
	
	@Column(unique = true, nullable = false, length = 100)
	private String email;

	@Column(length = 15)
	private String phone;
	
	private LocalDate dateOfBirth;
	
	@Enumerated(EnumType.STRING)
	@Column(length = 10)
	private Gender gender;
	
	@Column(nullable = false, length = 100)
	private String designation;
	
	@Column(precision = 10, scale = 2)
	private BigDecimal salary;
	
	@Column(nullable = false)
	private LocalDate joiningDate;
	
	/*
    * Address Information
    */
   @Column(length = 200)
   private String street;
   
   @Column(length = 100)
   private String city;
   
   @Column(length = 100)
   private String state;
   
   @Column(length = 10)
   private String zipCode;
   
   @Column(length = 100)
   private String country;
   
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "department_id")
   private Department department;
   
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "manager_id")
   private Employee manager;
   
   @OneToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "user_id", unique = true)
   private User user;
   
   @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
   private List<Leave> leaves = new ArrayList<>();
   
   @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
   private List<Attendance> attendances = new ArrayList<>();
   
   @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
   private LeaveBalance leaveBalance;
   
   @CreationTimestamp
   @Column(nullable = false, updatable = false)
   private LocalDateTime createdAt;
   
   @UpdateTimestamp
   @Column(nullable = false)
   private LocalDateTime updatedAt;
   
   public String getFullName() {
	   return firstName + " " + lastName;
   }
   
   public Boolean isManager() {
	   return false;
   }
}
