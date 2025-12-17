import jakarta.persistence.Column
import jakarta.persistence.ManyToOne
import java.math.BigDecimal
import java.time.LocalDate

data class BaseMessage(
    val code: Long? = null,
    val message: String? = null
)

data class WarehouseRequest(
    val name: String,
    val active: Boolean,
)

data class WarehouseResponse(
    val id: Long,
    val name: String,
    val active: Boolean,
)

data class UpdateWarehouse(
    val name: String?,
    val active: Boolean?,
)

data class EmployeeRequest(
    val name: String,
    val lastName: String?,
    val phone: String,
    val password: String,
    val warehouse: Long,
    val active: Boolean,
    val role: Role
)

data class EmployeeResponse(
    val id: Long,
    val name: String,
    val lastName: String?,
    val phone: String,
    val password: String,
    val employeeCode: Long,
    val warehouse_id: Long,
    val active: Boolean,
    val role: Role
)

data class UpdateEmployee(
    val name: String?,
    val lastName: String?,
    val phone: String?,
    val password: String?,
    val warehouse: Long?,
    val active: Boolean?,
    val role: Role?,
)

data class CategoryRequest(
    val name: String,
    val parentId: Long?,
    val active: Boolean,
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val parentId: Long?,
    val active: Boolean,
)

data class UpdateCategory(
    val name: String?,
    val parentId: Long?,
    val active: Boolean?,
)

data class UnitOfMeasurementRequest(
    val name: String,
    val calculation: MeasurementType,
    val active: Boolean,
)

data class UnitOfMeasurementResponse(
    val id: Long,
    val name: String,
    val active: Boolean,
)

data class UpdateUnitOfMeasurement(
    val name: String?,
    val active: Boolean?,
)

data class CurrencyTypeRequest(
    val name: String,
    val active: Boolean,
)

data class CurrencyTypeResponse(
    val id: Long,
    val name: String,
    val active: Boolean,
)

data class UpdateCurrencyType(
    val name: String?,
    val active: Boolean?,
)

data class SupplierRequest(
    val name: String,
    val phone: String,
)

data class SupplierResponse(
    val id: Long,
    val name: String,
    val phone: String,
)

data class UpdateSupplier(
    val name: String?,
    val phone: String?,
)

data class BuyTransactionItemRequest(
    val transactionId: Long,
    val transactionType: TransactionType,
    val productId: Long,
    val amount: BigDecimal,
    val price: BigDecimal,
    val sellPrice: BigDecimal,
    val expirationDate: LocalDate,
)

data class BuyTransactionRequest(
    val warehouseId: Long,
    val employeeId: Long,
    val supplierId: Long,
    val faktura: String,
    val transactionItem: List<BuyTransactionItemRequest>
)

data class TransactionItemRequest(
    val transactionId: Long,
    val productId: Long,
    val amount: BigDecimal,
    val price: BigDecimal,
)

data class TransactionRequest(
    val transactionType: TransactionType,
    val warehouseId: Long,
    val employeeId: Long,
    val supplierId: Long,
    val faktura: String,
    val transactionItem: List<TransactionItemRequest>
)

data class TransactionItemTop(
    var productId: Long,
    val expirationDate: LocalDate,
    val price: BigDecimal,
)




