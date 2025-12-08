export interface Animal {
  id?: number;
  name: string;
  type: AnimalType;
  breed: string;
  age: number;
  gender: Gender;
  size: Size;
  weight: number;
  color: string;
  description: string;
  healthInfo?: string;
  rescueHistory?: string;
  location: string;
  photoUrl?: string;
  adoptionStatus: AdoptionStatus;
  userId?: number;
  userName?: string;
  createdAt?: Date;
  updatedAt?: Date;
}

export enum AnimalType {
  DOG = 'DOG',
  CAT = 'CAT',
  BIRD = 'BIRD',
  OTHER = 'OTHER'
}

export enum Gender {
  MALE = 'MALE',
  FEMALE = 'FEMALE'
}

export enum Size {
  SMALL = 'SMALL',
  MEDIUM = 'MEDIUM',
  LARGE = 'LARGE'
}

export enum AdoptionStatus {
  AVAILABLE = 'AVAILABLE',
  IN_PROCESS = 'IN_PROCESS',
  ADOPTED = 'ADOPTED'
}