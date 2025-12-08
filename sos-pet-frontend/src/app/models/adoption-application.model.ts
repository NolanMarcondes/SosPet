export interface AdoptionApplication {
  id?: number;
  animalId: number;
  animalName?: string;
  applicantId?: number;
  applicantName?: string;
  applicantAge: number;
  occupation: string;
  monthlyIncome: number;
  housingType: HousingType;
  hasYard: boolean;
  hasOtherPets: boolean;
  otherPetsDescription?: string;
  previousExperience: string;
  reasonForAdoption: string;
  availableTime: number;
  agreedToTerms: boolean;
  status: ApplicationStatus;
  evaluatorComments?: string;
  createdAt?: Date;
  updatedAt?: Date;
}

export enum HousingType {
  HOUSE = 'HOUSE',
  APARTMENT = 'APARTMENT',
  FARM = 'FARM',
  OTHER = 'OTHER'
}

export enum ApplicationStatus {
  PENDING = 'PENDING',
  UNDER_REVIEW = 'UNDER_REVIEW',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  CANCELLED = 'CANCELLED'
}