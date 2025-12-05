package com.beaconfire.housingservice.entity;

import javax.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Facility {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private Integer houseId;
  private String type;
  private String description;
  private Integer quantity;

  @ManyToOne
  @JoinColumn(name = "houseId", insertable = false, updatable = false)
  private House house;

  @OneToMany(mappedBy = "facility")
  private List<FacilityReport> reports;
}
