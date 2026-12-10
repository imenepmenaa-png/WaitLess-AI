import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TicketsAttente } from './tickets-attente';

describe('TicketsAttente', () => {
  let component: TicketsAttente;
  let fixture: ComponentFixture<TicketsAttente>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TicketsAttente],
    }).compileComponents();

    fixture = TestBed.createComponent(TicketsAttente);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
