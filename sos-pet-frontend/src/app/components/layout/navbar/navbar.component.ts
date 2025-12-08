import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { UserRole } from '../../../models/user.model';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent implements OnInit {
  isMenuOpen = false;
  currentUser$ = this.authService.currentUser$;
  UserRole = UserRole;

  constructor(
    public authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {}

  toggleMenu(): void {
    this.isMenuOpen = !this.isMenuOpen;
  }

  logout(): void {
    this.authService.logout();
    this.isMenuOpen = false;
  }

  canManageAnimals(): boolean {
    return this.authService.hasAnyRole([
      UserRole.SHELTER,
      UserRole.PROTECTOR,
      UserRole.ADMIN
    ]);
  }

  isAdopter(): boolean {
    return this.authService.hasRole(UserRole.ADOPTER);
  }
}