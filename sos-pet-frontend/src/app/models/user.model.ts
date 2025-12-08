export interface User {
  id?: number;
  name: string;
  email: string;
  password?: string;
  phone: string;
  cpfCnpj: string;
  address: Address;
  role: UserRole;
  createdAt?: Date;
}

export interface Address {
  street: string;
  number: string;
  complement?: string;
  neighborhood: string;
  city: string;
  state: string;
  zipCode: string;
}

export enum UserRole {
  ADOPTER = 'ADOPTER',
  SHELTER = 'SHELTER',
  PROTECTOR = 'PROTECTOR',
  ADMIN = 'ADMIN'
}
