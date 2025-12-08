import { Address } from './user.model.js';
import { UserRole } from './user.model.js';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  phone: string;
  cpfCnpj: string;
  address: Address;
  role: UserRole;
}

export interface AuthResponse {
  token: string;
  type: string;
  id: number;
  email: string;
  role: UserRole;
}