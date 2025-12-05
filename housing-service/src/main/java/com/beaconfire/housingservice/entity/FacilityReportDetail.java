package com.beaconfire.housingservice.entity;

import javax.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacilityReportDetail {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  private Integer facilityReportId;
  private String employeeId;
  private String comment;
  private Date createDate;
  private Date lastModificationDate;

  @ManyToOne
  @JoinColumn(name = "facilityReportId", insertable = false, updatable = false)
  private FacilityReport facilityReport;
}
