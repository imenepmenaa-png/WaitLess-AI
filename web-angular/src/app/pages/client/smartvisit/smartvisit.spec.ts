import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Smartvisit } from './smartvisit';

describe('Smartvisit', () => {
  let component: Smartvisit;
  let fixture: ComponentFixture<Smartvisit>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Smartvisit],
    }).compileComponents();

    fixture = TestBed.createComponent(Smartvisit);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
