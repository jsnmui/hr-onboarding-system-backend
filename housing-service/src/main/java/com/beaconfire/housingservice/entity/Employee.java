package com.beaconfire.housingservice.entity;

import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

  @Id private ObjectId id;

  private Integer userId;
  private String firstName;
  private String preferredName;
  private String email;
  private String cellPhone;
  private Integer houseId;
}
