
package com.example.orderservice;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;

@AnalyzeClasses(
        packages = "com.example.orderservice",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArchitectureTest {

    // 1. Проверка зависимостей между слоями
    @ArchTest
    static final ArchRule layers = layeredArchitecture()
            .consideringAllDependencies()

            .layer("Controller").definedBy("..controller..")
            .layer("Service").definedBy("..service..")
            .layer("Application").definedBy("com.example.orderservice")

            .whereLayer("Controller").mayNotBeAccessedByAnyLayer()
            .whereLayer("Service").mayOnlyBeAccessedByLayers(
                    "Controller",
                    "Application"
            );

    // 2. Запрет циклических зависимостей
    @ArchTest
    static final ArchRule noCycles = slices()
            .matching("com.example.orderservice.(*)..")
            .should()
            .beFreeOfCycles();

    // 3. Контроллеры не должны возвращать Model напрямую
    @ArchTest
    static final ArchRule controllersReturnDto = methods()
            .that()
            .areDeclaredInClassesThat()
            .areAnnotatedWith(RestController.class)
            .and()
            .arePublic()
            .should()
            .notHaveRawReturnType(
                    resideInAPackage("..model..")
            );

    // 4. Проверка названия и расположения контроллеров
    @ArchTest
    static final ArchRule controllerNaming = classes()
            .that()
            .areAnnotatedWith(RestController.class)
            .should()
            .haveSimpleNameEndingWith("Controller")
            .andShould()
            .resideInAPackage("..controller..");

    // 5. V1 не должен зависеть от V2
    @ArchTest
    static final ArchRule v1DoesNotDependOnV2 = noClasses()
            .that()
            .haveSimpleName("OrderV1Controller")
            .should()
            .dependOnClassesThat()
            .haveSimpleName("OrderV2Controller");
}
