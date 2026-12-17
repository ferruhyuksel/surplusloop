// features/auth/schemas.ts — sahibi Ferruh. Sunucu kurallarıyla aynı (RegisterRequest, PasswordPolicy).
import { z } from 'zod';

export const passwordSchema = z
  .string()
  .min(8, 'En az 8 karakter olmalı')
  .max(72, 'En fazla 72 karakter olabilir')
  .regex(/\p{L}/u, 'En az bir harf içermeli')
  .regex(/\d/, 'En az bir rakam içermeli');

const phoneSchema = z.string().trim().regex(/^\+?[0-9 ]{10,20}$/, 'Geçerli bir telefon girin (örn. 0232 000 00 00)');

export const companyTypeSchema = z.enum(['CONTRACTOR', 'SUPPLIER', 'OTHER']);

export const loginSchema = z.object({
  email: z.string().trim().min(1, 'E-posta gerekli').email('Geçerli bir e-posta girin'),
  password: z.string().min(1, 'Şifre gerekli'),
});

export const registerSchema = z
  .object({
    fullName: z.string().trim().min(1, 'Ad soyad gerekli').max(100),
    email: z.string().trim().min(1, 'E-posta gerekli').email('Geçerli bir e-posta girin').max(120),
    password: passwordSchema,
    passwordConfirm: z.string(),
    isBuyer: z.boolean(),
    isSeller: z.boolean(),
    company: z.object({
      name: z.string().trim().min(1, 'Şirket adı gerekli').max(150),
      taxNumber: z.string().trim().regex(/^\d{10}$/, 'Vergi numarası 10 haneli olmalı'),
      city: z.string().trim().min(1, 'Şehir gerekli').max(50),
      phone: phoneSchema,
      companyType: companyTypeSchema,
    }),
  })
  .refine((v) => v.password === v.passwordConfirm, { path: ['passwordConfirm'], message: 'Şifreler eşleşmiyor' })
  .refine((v) => v.isBuyer || v.isSeller, { path: ['isSeller'], message: 'En az bir rol seçin' });

export const profileSchema = z.object({
  fullName: z.string().trim().min(1, 'Ad soyad gerekli').max(100),
});

export const companySchema = z.object({
  name: z.string().trim().min(1, 'Şirket adı gerekli').max(150),
  city: z.string().trim().min(1, 'Şehir gerekli').max(50),
  phone: phoneSchema,
  companyType: companyTypeSchema,
});

export const passwordChangeSchema = z
  .object({
    currentPassword: z.string().min(1, 'Mevcut şifre gerekli'),
    newPassword: passwordSchema,
    newPasswordConfirm: z.string(),
  })
  .refine((v) => v.newPassword === v.newPasswordConfirm, { path: ['newPasswordConfirm'], message: 'Şifreler eşleşmiyor' });

export type LoginForm = z.infer<typeof loginSchema>;
export type RegisterForm = z.infer<typeof registerSchema>;
export type ProfileForm = z.infer<typeof profileSchema>;
export type CompanyForm = z.infer<typeof companySchema>;
export type PasswordChangeForm = z.infer<typeof passwordChangeSchema>;
