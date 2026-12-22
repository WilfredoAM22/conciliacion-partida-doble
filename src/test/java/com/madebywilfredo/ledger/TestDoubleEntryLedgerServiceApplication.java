package com.madebywilfredo.ledger;

import org.springframework.boot.SpringApplication;

public class TestDoubleEntryLedgerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(DoubleEntryLedgerServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
