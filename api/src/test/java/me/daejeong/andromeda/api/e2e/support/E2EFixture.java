package me.daejeong.andromeda.api.e2e.support;

import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.domain.user.User;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
import me.daejeong.andromeda.common.repository.partner.CustomerRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.repository.user.DepartmentRepository;
import me.daejeong.andromeda.common.repository.user.RoleRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * E2E 테스트용 마스터 데이터 생성.
 *
 * <p>E2E 테스트에 필요한 마스터 데이터를 실제 DB에 저장합니다. 기존 testFixtures의 Entity 생성 메서드를 활용하여 Repository를 통해 저장합니다.
 *
 * <p>사용 예시:
 *
 * <pre>{@code
 * @BeforeEach
 * void setUp() {
 *     testData.cleanUp();
 *     fixture.setupBasicMasterData();
 * }
 * }</pre>
 */
@Component
public class E2EFixture {

  private final UnitRepository unitRepository;
  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;
  private final WarehouseRepository warehouseRepository;
  private final LocationRepository locationRepository;
  private final SupplierRepository supplierRepository;
  private final CustomerRepository customerRepository;
  private final DepartmentRepository departmentRepository;
  private final RoleRepository roleRepository;
  private final UserRepository userRepository;

  public E2EFixture(
      UnitRepository unitRepository,
      CategoryRepository categoryRepository,
      ProductRepository productRepository,
      WarehouseRepository warehouseRepository,
      LocationRepository locationRepository,
      SupplierRepository supplierRepository,
      CustomerRepository customerRepository,
      DepartmentRepository departmentRepository,
      RoleRepository roleRepository,
      UserRepository userRepository) {
    this.unitRepository = unitRepository;
    this.categoryRepository = categoryRepository;
    this.productRepository = productRepository;
    this.warehouseRepository = warehouseRepository;
    this.locationRepository = locationRepository;
    this.supplierRepository = supplierRepository;
    this.customerRepository = customerRepository;
    this.departmentRepository = departmentRepository;
    this.roleRepository = roleRepository;
    this.userRepository = userRepository;
  }

  // ========== 기본 마스터 데이터 ==========

  /** 모든 기본 마스터 데이터 설정 (E2E 테스트 시작 전 호출) */
  @Transactional
  public void setupBasicMasterData() {
    setupUnits();
    setupCategories();
    setupWarehouses();
    setupPartners();
    setupUserMasterData();
  }

  // ========== 단위 (Unit) ==========

  @Transactional
  public Unit setupEaUnit() {
    return unitRepository
        .findById("EA")
        .orElseGet(
            () ->
                unitRepository.save(
                    Unit.builder()
                        .code("EA")
                        .name("개")
                        .allowDecimal(false)
                        .description("개수 단위")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Unit setupBoxUnit() {
    return unitRepository
        .findById("BOX")
        .orElseGet(
            () ->
                unitRepository.save(
                    Unit.builder()
                        .code("BOX")
                        .name("박스")
                        .allowDecimal(false)
                        .description("박스 단위")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public void setupUnits() {
    setupEaUnit();
    setupBoxUnit();
  }

  // ========== 카테고리 (Category) ==========

  @Transactional
  public Category setupElectronicsCategory() {
    return categoryRepository
        .findByCode("ELEC")
        .orElseGet(
            () ->
                categoryRepository.save(
                    Category.builder()
                        .code("ELEC")
                        .name("전자제품")
                        .description("전자제품 카테고리")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Category setupFoodCategory() {
    return categoryRepository
        .findByCode("FOOD")
        .orElseGet(
            () ->
                categoryRepository.save(
                    Category.builder()
                        .code("FOOD")
                        .name("식품")
                        .description("식품 카테고리")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public void setupCategories() {
    setupElectronicsCategory();
    setupFoodCategory();
  }

  // ========== 상품 (Product) ==========

  @Transactional
  public Product setupProduct(String code, String name, Category category, Unit baseUnit) {
    return productRepository
        .findByCode(code)
        .orElseGet(
            () ->
                productRepository.save(
                    Product.builder()
                        .code(code)
                        .name(name)
                        .category(category)
                        .baseUnit(baseUnit)
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Product setupTestProduct() {
    var unit = setupEaUnit();
    var category = setupElectronicsCategory();
    return setupProduct("PROD-001", "테스트 상품", category, unit);
  }

  // ========== 창고 (Warehouse) ==========

  @Transactional
  public Warehouse setupMainWarehouse() {
    return warehouseRepository
        .findByCode("WH-001")
        .orElseGet(
            () ->
                warehouseRepository.save(
                    Warehouse.builder()
                        .code("WH-001")
                        .name("메인 창고")
                        .address("서울시 강남구 테헤란로 123")
                        .description("본사 물류 창고")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Warehouse setupSecondWarehouse() {
    return warehouseRepository
        .findByCode("WH-002")
        .orElseGet(
            () ->
                warehouseRepository.save(
                    Warehouse.builder()
                        .code("WH-002")
                        .name("부산 창고")
                        .address("부산시 해운대구 센텀로 456")
                        .description("부산 물류 창고")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public void setupWarehouses() {
    setupMainWarehouse();
    setupSecondWarehouse();
  }

  // ========== 로케이션 (Location) ==========

  @Transactional
  public Location setupLocation(String code, String name, Warehouse warehouse) {
    return locationRepository
        .findByCode(code)
        .orElseGet(
            () ->
                locationRepository.save(
                    Location.builder()
                        .code(code)
                        .name(name)
                        .warehouse(warehouse)
                        .zone("A")
                        .aisle("01")
                        .rack("01")
                        .level("01")
                        .locationType("STORAGE")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Location setupMainLocation() {
    var warehouse = setupMainWarehouse();
    return setupLocation("LOC-A01-01", "메인 로케이션", warehouse);
  }

  // ========== 공급업체/고객 (Supplier/Customer) ==========

  @Transactional
  public Supplier setupSupplier() {
    return supplierRepository
        .findByCode("SUP-001")
        .orElseGet(
            () ->
                supplierRepository.save(
                    Supplier.builder()
                        .code("SUP-001")
                        .name("테스트 공급업체")
                        .businessRegistrationNumber("123-45-67890")
                        .contactName("김공급")
                        .contactPhone("010-1111-1111")
                        .contactEmail("supplier@test.com")
                        .address("서울시 강남구")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Customer setupCustomer() {
    return customerRepository
        .findByCode("CUS-001")
        .orElseGet(
            () ->
                customerRepository.save(
                    Customer.builder()
                        .code("CUS-001")
                        .name("테스트 고객")
                        .customerType("CORPORATE")
                        .businessRegistrationNumber("987-65-43210")
                        .contactName("이고객")
                        .contactPhone("010-2222-2222")
                        .contactEmail("customer@test.com")
                        .shippingAddress("서울시 서초구")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public void setupPartners() {
    setupSupplier();
    setupCustomer();
  }

  // ========== 사용자 마스터 (Department/Role/User) ==========

  @Transactional
  public Department setupDepartment() {
    return departmentRepository
        .findByCode("DEPT-001")
        .orElseGet(
            () ->
                departmentRepository.save(
                    Department.builder()
                        .code("DEPT-001")
                        .name("개발팀")
                        .description("소프트웨어 개발 부서")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Role setupAdminRole() {
    return roleRepository
        .findByCode("ROLE_ADMIN")
        .orElseGet(
            () ->
                roleRepository.save(
                    Role.builder()
                        .code("ROLE_ADMIN")
                        .name("관리자")
                        .description("시스템 전체 관리 권한")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public Role setupUserRole() {
    return roleRepository
        .findByCode("ROLE_USER")
        .orElseGet(
            () ->
                roleRepository.save(
                    Role.builder()
                        .code("ROLE_USER")
                        .name("일반 사용자")
                        .description("기본 조회 권한")
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public User setupAdminUser() {
    var department = setupDepartment();
    var role = setupAdminRole();
    return userRepository
        .findByLoginId("admin")
        .orElseGet(
            () ->
                userRepository.save(
                    User.builder()
                        .loginId("admin")
                        .password("encodedAdminPassword")
                        .name("관리자")
                        .email("admin@test.com")
                        .phone("010-0000-0000")
                        .department(department)
                        .role(role)
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public User setupTestUser() {
    var department = setupDepartment();
    var role = setupUserRole();
    return userRepository
        .findByLoginId("testuser")
        .orElseGet(
            () ->
                userRepository.save(
                    User.builder()
                        .loginId("testuser")
                        .password("encodedTestPassword")
                        .name("테스트 사용자")
                        .email("testuser@test.com")
                        .phone("010-1234-5678")
                        .department(department)
                        .role(role)
                        .createdBy(1L)
                        .build()));
  }

  @Transactional
  public void setupUserMasterData() {
    setupDepartment();
    setupAdminRole();
    setupUserRole();
    setupAdminUser();
    setupTestUser();
  }
}
