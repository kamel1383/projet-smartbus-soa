package tn.smartbus.transport.projection;

import org.springframework.data.rest.core.config.Projection;
import tn.smartbus.transport.entity.BusCategory;

@Projection(name = "summary", types = BusCategory.class)
public interface BusCategoryProjection {

    String getId();

    String getName();
}