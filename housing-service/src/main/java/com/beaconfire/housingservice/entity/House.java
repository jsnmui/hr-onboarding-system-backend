package com.beaconfire.housingservice.entity;

import javax.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class House {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private String address;
  private Integer maxOccupant;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "landlord_id", referencedColumnName = "id")
  private Landlord landlord;

  @OneToMany(mappedBy = "house")
  private List<Facility> facilities;
}
