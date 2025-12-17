import jakarta.persistence.EntityManager
import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.support.JpaEntityInformation
import org.springframework.data.jpa.repository.support.SimpleJpaRepository
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.data.repository.findByIdOrNull
import org.springframework.data.repository.query.Param
import java.math.BigDecimal
import java.time.LocalDate

@NoRepositoryBean
interface BaseRepository<T : BaseEntity> : JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    fun findByIdAndDeletedFalse(id: Long): T?
    fun trash(id: Long): T?
    fun trashList(ids: List<Long>): List<T?>
    fun findAllNotDeleted(): List<T>
    fun findAllNotDeletedForPageable(pageable: Pageable): Page<T>
    fun saveAndRefresh(t: T): T
}

class BaseRepositoryImpl<T : BaseEntity>(
    entityInformation: JpaEntityInformation<T, Long>,
    private val entityManager: EntityManager
) : SimpleJpaRepository<T, Long>(entityInformation, entityManager), BaseRepository<T> {

    val isNotDeletedSpecification = Specification<T> { root, _, cb -> cb.equal(root.get<Boolean>("deleted"), false) }

    override fun findByIdAndDeletedFalse(id: Long) = findByIdOrNull(id)?.run { if (deleted) null else this }

    @Transactional
    override fun trash(id: Long): T? = findByIdOrNull(id)?.run {
        deleted = true
        save(this)
    }

    override fun findAllNotDeleted(): List<T> = findAll(isNotDeletedSpecification)
    override fun findAllNotDeletedForPageable(pageable: Pageable): Page<T> =
        findAll(isNotDeletedSpecification, pageable)

    override fun trashList(ids: List<Long>): List<T?> = ids.map { trash(it) }

    @Transactional
    override fun saveAndRefresh(t: T): T {
        return save(t).apply { entityManager.refresh(this) }
    }
}

interface WarehouseRepository : BaseRepository<Warehouse> {
    @Query("""
        select w from Warehouse w where w.name = :name and w.deleted = false and w.active = true 
    """)
    fun checkByName(name: String): Warehouse?

    @Query("""
        select w from Warehouse w where w.id= :id and w.deleted = false and w.active = true
    """)
    fun checkWarehouse(id: Long): Warehouse?
}

interface EmployeeRepository : BaseRepository<Employee> {
    @Query("""
        select e from Employee e where e.name = :name and e.deleted = false
    """)
    fun checkByName(name: String): Employee?

    @Query("""
        select e from Employee e where e.warehouse.id = :id and e.warehouse.active = true and e.deleted = false 
    """)
    fun checkWarehouse(id: Long): Employee?

    @Query("""
        select e from Employee e where e.phone = :phone and e.deleted = false
    """)
    fun checkPhoneNumber(phone: String): Employee?

    @Query("""
        select e from Employee e where e.id = :id and e.active = true and e.deleted = false
    """)
    fun checkActiveById(id: Long): Employee?
}

interface CategoryRepository : BaseRepository<Category> {
    @Query("""
        select w from Category w where w.name = :name and w.active = false
    """)
    fun checkName(name: String): Category?
}

interface UnitOfMeasurementRepository : BaseRepository<UnitOfMeasurement> {
    @Query("""
     select u from UnitOfMeasurement u where u.name = :name and u.deleted = false 
    """)
    fun checkName(name: String): UnitOfMeasurement?
}

interface ProductRepository : BaseRepository<Product>

interface   SupplierRepository : BaseRepository<Supplier> {
    @Query("""
        select s from Supplier s where s.name = :name and s.deleted = false
    """)
    fun checkName(name: String): Supplier?

    @Query("""
        select s from Supplier s where s.phone = :phone and s.deleted = false
    """)
    fun checkPhoneNumber(phone: String): Supplier?
}

interface WarehouseGoodsRepository : BaseRepository<WarehouseGoods> {
    @Query("""
        select w from WarehouseGoods w where w.productName = :productName 
    """)
    fun checkProductName(productName: String): WarehouseGoods?

    @Query("""
        select w from WarehouseGoods w where w.productName = :productName and w.amount > :amount
    """)
    fun checkProductAmount(amount: BigDecimal): WarehouseGoods?
}

interface TransactionItemRepository : BaseRepository<TransactionItem> {
    @Query("""select sum(t.amount * t.price) from TransactionItem t where t.date = :date""")
    fun totalPriceByDate(@Param("date") date: LocalDate): BigDecimal?

    @Query("""select t from TransactionItem t where t.date = :date order by (t.amount * t.price) desc limit 1""")
    fun maxTotalAmount(@Param("date") date: LocalDate): TransactionItem?

    @Query("""
        select t from TransactionItem t where t.date between :fromDate and :toDate order by t.date desc
    """)
    fun findByDateBetween(@Param("toDate") toDate: LocalDate, @Param("fromDate") fromDate: LocalDate): List<TransactionItem>
}

interface TransactionRepository : BaseRepository<Transaction>{

}



