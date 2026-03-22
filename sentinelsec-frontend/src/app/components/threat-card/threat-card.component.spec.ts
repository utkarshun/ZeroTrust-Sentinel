import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ThreatCardComponent } from './threat-card.component';

describe('ThreatCardComponent', () => {
  let component: ThreatCardComponent;
  let fixture: ComponentFixture<ThreatCardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ThreatCardComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ThreatCardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
