import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MonGuichet } from './mon-guichet';

describe('MonGuichet', () => {
  let component: MonGuichet;
  let fixture: ComponentFixture<MonGuichet>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MonGuichet],
    }).compileComponents();

    fixture = TestBed.createComponent(MonGuichet);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
