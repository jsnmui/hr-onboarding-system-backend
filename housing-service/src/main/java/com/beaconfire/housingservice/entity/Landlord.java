package com.beaconfire.housingservice.entity;

import javax.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Landlord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private String firstName;
  private String lastName;
  private String email;
  private String cellPhone;

  @OneToMany(mappedBy = "landlord")
  private List<House> houses;
}
