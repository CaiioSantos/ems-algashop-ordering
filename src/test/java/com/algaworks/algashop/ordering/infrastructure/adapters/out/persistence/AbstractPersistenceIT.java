package com.algaworks.algashop.ordering.infrastructure.adapters.out.persistence;

import com.algaworks.algashop.ordering.core.application.security.SecurityChecks;
import com.algaworks.algashop.ordering.core.domain.model.customer.CustomerTestDataBuilder;
import com.algaworks.algashop.ordering.infrastructure.config.auditing.SpringDataAuditingConfig;
import com.algaworks.algashop.ordering.utils.TestContainerPostgresSqlConfig;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestContainerPostgresSqlConfig.class, SpringDataAuditingConfig.class})
public abstract class AbstractPersistenceIT {

	@MockitoBean
	protected SecurityChecks securityChecks;

	@BeforeEach
	void configureAuditor() {
		Mockito.when(securityChecks.isAuthenticated()).thenReturn(true);
		Mockito.when(securityChecks.isMachineAuthenticated()).thenReturn(false);
		Mockito.when(securityChecks.getAuthenticatedUserId())
				.thenReturn(CustomerTestDataBuilder.DEFAULT_CUSTOMER_ID.value());
	}

}