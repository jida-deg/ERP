import { z } from "zod";

const nameSchema = z
  .string()
  .trim()
  .min(1)
  .max(100)
  .regex(/^[\p{L}][\p{L} '\-]*$/u);

const dateSchema = z.string().regex(/^\d{4}-\d{2}-\d{2}$/);

export const employmentTypes = [
  "PERMANENT",
  "CONTRACT",
  "TEMPORARY",
  "INTERN",
] as const;

export type EmploymentType = (typeof employmentTypes)[number];

export const employeeSchema = z.object({
  employeeCode: z.string().trim().min(1).max(30),
  firstName: nameSchema,
  lastName: nameSchema,
  birthDate: dateSchema.optional(),
  email: z.string().trim().email().max(150),
  phoneNumber: z.string().max(20).optional(),
  hireDate: dateSchema,
  employmentType: z.enum(employmentTypes),
  departmentId: z.string().optional(),
  positionId: z.string().optional(),
});

export type Employee = z.infer<typeof employeeSchema>;
export default employeeSchema;