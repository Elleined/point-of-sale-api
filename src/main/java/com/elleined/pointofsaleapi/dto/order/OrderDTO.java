package com.elleined.pointofsaleapi.dto.order;

import com.elleined.pointofsaleapi.dto.DTO;
import com.elleined.pointofsaleapi.dto.user.CustomerDTO;
import com.elleined.pointofsaleapi.dto.user.StaffDTO;
import com.elleined.pointofsaleapi.model.order.Order;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class OrderDTO extends DTO {
    private Order.Status status;
    private CustomerDTO customerDTO;
    private StaffDTO staffDTO;
}
