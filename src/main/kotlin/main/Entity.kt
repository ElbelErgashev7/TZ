import jakarta.persistence.*
import org.hibernate.annotations.ColumnDefault
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class BaseEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    @CreatedDate @Temporal(TemporalType.TIMESTAMP) var createdDate: LocalDate? = null,
    @LastModifiedDate @Temporal(TemporalType.TIMESTAMP) var modifiedDate: LocalDate? = null,
    @CreatedBy var createdBy: Long? = null,
    @LastModifiedBy var lastModifiedBy: Long? = null,
    @Column(nullable = false) @ColumnDefault(value = "false") var deleted: Boolean = false
)

@Entity
class Warehouse(
    @Column(nullable = false, unique = true) var name: String,
    @Column(nullable = false) var active: Boolean
) : BaseEntity() {}

@Entity
class Employee(
    @Column(nullable = false, unique = true) var name: String,
    @Column(nullable = false) var lastName: String?,
    @Column(nullable = false, unique = true) var phone: String,
    val employeeCode: Long? = null,
    @Column(nullable = false) var password: String,
    @ManyToOne var warehouse: Warehouse,
    @Column(nullable = false) var active: Boolean,
    @Column(nullable = false, length = 32 ) var role: Role
) : BaseEntity() {}

@Entity
class Category(
    @Column(nullable = false, unique = true) var name: String,
    @Column(nullable = false) var parentId: Long?,
    @Column(nullable = false) var active: Boolean
) : BaseEntity()

@Entity
class UnitOfMeasurement(
    @Column(nullable = false, unique = true) var name: String,
    @Column(nullable = false) var calculation: MeasurementType,
    @Column(nullable = false) var active: Boolean,
) : BaseEntity()


@Entity
class Product(
    @Column(nullable = false, unique = true) var name: String,
    @ManyToOne var category: Category,
    @Column(nullable = false) var image: String,
    @Column(nullable = false) var uniqueCode: Long,
    @Column(nullable = false) var expirationDate: LocalDate?,
    @ManyToOne var unitOfMeasure: UnitOfMeasurement
) : BaseEntity()

@Entity
class Supplier(
    @Column(nullable = false, unique = true) var name: String,
    @Column(nullable = false, unique = true) var phone: String,
) : BaseEntity()

@Entity
class Transaction(
    @Column(nullable = false) var date: LocalDate,
    @ManyToOne var warehouse: Warehouse,
    @ManyToOne var employee: Employee? = null,
    @ManyToOne var supplier: Supplier? = null,
    @Column(nullable = false) var faktura: String,
    @Column(nullable = false) var uniqueCode: Long,
): BaseEntity()

@Entity
class TransactionItem(
    @Column(nullable = false) var date: LocalDate,
    @ManyToOne var transaction: Transaction,
    @Column(nullable =false) var type: TransactionType,
    @ManyToOne var product: Product,
    @Column(nullable = false) var amount: BigDecimal,
    @Column(nullable = false) var price: BigDecimal,
    var sellPrice: BigDecimal?,
    var expirationDate: LocalDate?,
): BaseEntity()

@Entity
class WarehouseGoods(
    @Column(nullable = false, unique = true) var productName: String,
    @ManyToOne var warehouse: Warehouse,
    @ManyToOne var product: Product,
    @ManyToOne var unitOfMeasurement: UnitOfMeasurement,
    @Column(nullable = false) var balance: BigDecimal,
    @Column(nullable = false) var amount: BigDecimal,
): BaseEntity() {}






//
//class Transaction (
//    type: //INCOME, SALE, RETURN_SUPPLIER, BRAK
//)
//
//
//class TransactionItem (
//    transactionID
//)


//@Entity
//class Sale(
//    @Column(nullable = false) var date: LocalDate,
//    @OneToOne var warehouse: Warehouse,
//    @OneToOne var currencyType: CurrencyType,
//    @Column(nullable = false) var faktura: String?,
//    @Column(nullable = false) var sale: Long
//) : BaseEntity()
//
//@Entity
//class ProductOutput(
//    @OneToOne var product: Product,
//    @OneToOne var sale: Sale,
//    @OneToOne var unitOfMeasurement: UnitOfMeasurement,
//    @Column(nullable = false) var balance: BigDecimal,
//    @Column(nullable = false) var amount: BigDecimal
//) : BaseEntity() {}
//
//@Entity
//class Income(
//    @Column(nullable = false) var date: LocalDate,
//    @ManyToOne var warehouse: Warehouse,
//    @ManyToOne var supplier: Supplier,
//    @Column(nullable = false) var faktura: String,
//    @ManyToOne var currencyType: CurrencyType,
//) : BaseEntity()
//
//@Entity
//class ProductInput(
//    @ManyToOne var income: Income,
//    @ManyToOne var product: Product,
//    @ManyToOne var unitOfMeasurement: UnitOfMeasurement,
//    @Column(nullable = false) var balance: BigDecimal,
//    @Column(nullable = false) var amount: BigDecimal,
//    @Column(nullable = false) var date: LocalDate,
//    @Column(nullable = false) var sellAmount: BigDecimal
//) : BaseEntity() {}
