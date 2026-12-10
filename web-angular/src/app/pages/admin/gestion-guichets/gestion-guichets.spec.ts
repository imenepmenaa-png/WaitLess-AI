import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GestionGuichets } from './gestion-guichets';

describe('GestionGuichets', () => {
  let component: GestionGuichets;
  let fixture: ComponentFixture<GestionGuichets>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionGuichets],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionGuichets);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
