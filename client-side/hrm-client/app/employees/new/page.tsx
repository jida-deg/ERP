"use client";

import { ChangeEvent, FormEvent, useState } from "react";
import styles from "./EmployeeForm.module.css";
import {createEmployee} from "@/api-gateway/employee.api"; 

export default function NewEmployeePage() {

  const [formData, setFormData] = useState({
    firstName: "",
    lastName: "",
    email: "",
    phoneNumber: "",
    position: "",
    department: "",
    startDate: "",
    hireDate: "",
    salary: "",
  });

//   function handleChange(event: ChangeEvent<HTMLInputElement>) {
//     const { name, value } = event.target;
//     setFormData((prevData) => ({
//       ...prevData,
//       [name]: value,
//     }));
//   }


function handleChange(event: ChangeEvent<HTMLInputElement>){
    const { name, value } = event.target;
    setFormData((prevData) => ({
        ...prevData,
        [name]: value,
    }));
}
// async function handleSubmit(data: createEmployee) {
//   try{
//     const employeeData = await createEmployee(data);
//     console.log("Employee registered successfully:", employeeData);
//     alert("employee registered successfully")

//   }
//   catch (error) {
//     console.error("Error creating employee:", error);     
//     alert("Employee registered is failed");

//   }
// }


async  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
   try{
    const employeeData = await createEmployee({
      ...formData,
      startDate: new Date(formData.startDate),
      hireDate: new Date(formData.hireDate),
      salary: Number(formData.salary),
    });
    console.log("Employee registered successfully:", employeeData);
    alert("employee registered successfully")

  }
  catch (error) {
    console.error("Error creating employee:", error);     
    alert("Employee registered is failed");

  }


    // Handle form submission logic here (e.g., send data to the server)
    console.log("Form submitted:", formData);
  }


  

  return (
    <div className={styles.container}>
      <h1 className={styles.title}>Register New Employee</h1>

      <form className={styles.form} onSubmit={handleSubmit}>
        <div className={styles.field}>
          <label htmlFor="firstName">First Name</label>
          <input id="firstName" name="firstName" type="text" 
          value={formData.firstName} onChange={handleChange}
          required />
        </div>

        <div className={styles.field}>
          <label htmlFor="lastName">Last Name</label>
          <input id="lastName" name="lastName" type="text" required 
          value={formData.lastName} onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="email">Email</label>
          <input id="email" name="email" type="email" 
          value={formData.email} onChange={handleChange}
          required />
        </div>

        <div className={styles.field}>
          <label htmlFor="phoneNumber">Phone Number</label>
          <input id="phoneNumber" name="phoneNumber" type="tel" 
          value={formData.phoneNumber} onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="position">Position</label>
          <input id="position" name="position" type="text"
          value={formData.position} onChange={handleChange} required />
        </div>

        <div className={styles.field}>
          <label htmlFor="department">Department</label>
          <input id="department" name="department" type="text"
          value={formData.department} onChange={handleChange} required />
        </div>

        <div className={styles.field}>
          <label htmlFor="startDate">Start Date</label>
          <input id="startDate" name="startDate" type="date"
          value={formData.startDate} onChange={handleChange} required />
        </div>

        <div className={styles.field}>
          <label htmlFor="hireDate">Hire Date</label>
          <input id="hireDate" name="hireDate" type="date" required 
          value={formData.hireDate} onChange={handleChange}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="salary">Salary</label>
          <input id="salary" name="salary" type="number" min="0.01" step="0.01"
          value={formData.salary} onChange={handleChange} required />
        </div>

        <button type="submit" className={styles.submitButton}>
          Register Employee
        </button>
      </form>
    </div>
  );
}