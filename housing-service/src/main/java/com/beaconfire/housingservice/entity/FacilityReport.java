package com.beaconfire.housingservice.entity;

import javax.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacilityReport {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private Integer facilityId;
  private String employeeId;
  private String title;
  private String description;
  private Date createDate;
  private String status;

  @ManyToOne
  @JoinColumn(name = "facilityId", insertable = false, updatable = false)
  private Facility facility;

  @OneToMany(mappedBy = "facilityReport")
  private List<FacilityReportDetail> comments;
}
