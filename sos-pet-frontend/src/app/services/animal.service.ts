import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Animal, AnimalType, Size, AdoptionStatus } from '../models/animal.model';

export interface AnimalFilter {
  type?: AnimalType;
  size?: Size;
  status?: AdoptionStatus;
  searchTerm?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AnimalService {
  private apiUrl = `${environment.apiUrl}/animals`;
  
  // Subject para forçar refresh
  private _refreshAnimals = new Subject<void>();
  public refreshAnimals$ = this._refreshAnimals.asObservable();

  constructor(private http: HttpClient) {}

  // Listar todos os animais disponíveis (público)
  getAvailableAnimals(): Observable<Animal[]> {
    return this.http.get<Animal[]>(`${this.apiUrl}/available`, {
      headers: this.getNoCacheHeaders()
    });
  }

  // Buscar animais com filtros
  searchAnimals(filter: AnimalFilter): Observable<Animal[]> {
    let params = new HttpParams();
    
    if (filter.type) params = params.set('type', filter.type);
    if (filter.size) params = params.set('size', filter.size);
    if (filter.status) params = params.set('status', filter.status);
    if (filter.searchTerm) params = params.set('search', filter.searchTerm);

    return this.http.get<Animal[]>(`${this.apiUrl}/search`, { 
      params,
      headers: this.getNoCacheHeaders()
    });
  }

  // Obter animal por ID
  getAnimalById(id: number): Observable<Animal> {
    return this.http.get<Animal>(`${this.apiUrl}/${id}`, {
      headers: this.getNoCacheHeaders()
    });
  }

  // Listar animais do usuário logado (SHELTER/PROTECTOR)
  getMyAnimals(): Observable<Animal[]> {
    // Adiciona timestamp para evitar cache
    const timestamp = new Date().getTime();
    return this.http.get<Animal[]>(`${this.apiUrl}/my-animals?_t=${timestamp}`, {
      headers: this.getNoCacheHeaders()
    });
  }

  // Criar animal (SHELTER/PROTECTOR/ADMIN)
  createAnimal(animal: Animal): Observable<Animal> {
    return this.http.post<Animal>(this.apiUrl, animal);
  }

  // Atualizar animal (SHELTER/PROTECTOR/ADMIN)
  updateAnimal(id: number, animal: Animal): Observable<Animal> {
    return this.http.put<Animal>(`${this.apiUrl}/${id}`, animal);
  }

  // Deletar animal (SHELTER/PROTECTOR/ADMIN)
   deleteAnimal(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => {
        console.log('🔔 Animal deletado, emitindo evento de refresh');
        this._refreshAnimals.next();
      })
    );
  }


  // Atualizar status de adoção
  updateAdoptionStatus(id: number, status: AdoptionStatus): Observable<Animal> {
    return this.http.patch<Animal>(`${this.apiUrl}/${id}/status`, { status });
  }

  // Upload de foto
  uploadPhoto(animalId: number, file: File): Observable<{ photoUrl: string }> {
    const formData = new FormData();
    formData.append('photo', file);
    return this.http.post<{ photoUrl: string }>(`${this.apiUrl}/${animalId}/photo`, formData);
  }

  // Headers para evitar cache
  private getNoCacheHeaders(): HttpHeaders {
    return new HttpHeaders({
      'Cache-Control': 'no-cache, no-store, must-revalidate, post-check=0, pre-check=0',
      'Pragma': 'no-cache',
      'Expires': '0'
    });
  }

  // Helpers para labels
  getAnimalTypeLabel(type: AnimalType): string {
    const labels: Record<AnimalType, string> = {
      [AnimalType.DOG]: 'Cachorro',
      [AnimalType.CAT]: 'Gato',
      [AnimalType.BIRD]: 'Pássaro',
      [AnimalType.OTHER]: 'Outro'
    };
    return labels[type];
  }

  getSizeLabel(size: Size): string {
    const labels: Record<Size, string> = {
      [Size.SMALL]: 'Pequeno',
      [Size.MEDIUM]: 'Médio',
      [Size.LARGE]: 'Grande'
    };
    return labels[size];
  }

  getStatusLabel(status: AdoptionStatus): string {
    const labels: Record<AdoptionStatus, string> = {
      [AdoptionStatus.AVAILABLE]: 'Disponível',
      [AdoptionStatus.IN_PROCESS]: 'Em Processo',
      [AdoptionStatus.ADOPTED]: 'Adotado'
    };
    return labels[status];
  }

  getStatusColor(status: AdoptionStatus): string {
    const colors: Record<AdoptionStatus, string> = {
      [AdoptionStatus.AVAILABLE]: 'success',
      [AdoptionStatus.IN_PROCESS]: 'warning',
      [AdoptionStatus.ADOPTED]: 'secondary'
    };
    return colors[status];
  }
}