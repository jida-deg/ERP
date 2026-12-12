import {z} from "zod";


const newSchema = z
  .string()
  .min(2, "This field is required")
  .regex(/^[A-Za-z]+$/, "Only letters are allowed");

export const employeeSchema = z.object({
  firstName: newSchema, 
  lastName: newSchema,
  email: z.string().email("Invalid email address"),
  phoneNumber: z.string().optional(),
  position: z.string().min(1, "Position is required"),
  department: z.string().min(1, "Department is required"),
  startDate: z.date(),
  hireDate: z.date().refine((date) => date <= new Date(), "Hire date cannot be in the future"),
  salary: z.number().positive("Salary must be a positive number"),
});

export type Employee = z.infer<typeof employeeSchema>;
export default employeeSchema;