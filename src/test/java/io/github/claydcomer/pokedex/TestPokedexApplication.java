package io.github.claydcomer.pokedex;

import org.springframework.boot.SpringApplication;

public class TestPokedexApplication {

	static void main(String[] args) {
		SpringApplication.from(PokeDexApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
