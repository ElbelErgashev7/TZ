import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

import java.util.concurrent.ThreadLocalRandom

fun uniqueCode(): Long {
    return ThreadLocalRandom.current().nextLong(100_000_000, 1_000_000_000)
}

interface WarehouseService {
    fun create(warehouseRequest: WarehouseRequest)
    fun delete(id: Long)
    fun findAll(): List<WarehouseResponse>
    fun findById(id: Long): WarehouseResponse
    fun update(id: Long, updatedWarehouseRequest: UpdateWarehouse)
}

@Service
class WarehouseServiceImpl(
    private val warehouseRepository: WarehouseRepository,
    private val warehouseMapper: WarehouseMapper,
    private val employeeRepository: EmployeeRepository
) : WarehouseService {
    override fun create(warehouseRequest: WarehouseRequest) {
        warehouseRepository.checkByName(warehouseRequest.name)?.let {
            throw WarehouseAlreadyExistsException()
        }
        warehouseRepository.save(warehouseMapper.toEntity(warehouseRequest))
    }

    override fun delete(id: Long) {
        warehouseRepository.findByIdAndDeletedFalse(id) ?: throw WarehouseNotFoundException()
        employeeRepository.checkWarehouse(id)?.let {
            throw EmployeeIsTiedToIdException()
        } ?: run {
            warehouseRepository.trash(id)
        }
    }

    override fun findAll(): List<WarehouseResponse> {
        val warehouses = warehouseRepository.findAllNotDeleted().map {
            warehouseMapper.fromEntity(it)
        }
        if (warehouses.isEmpty()) throw WarehouseNotFoundException()
        return warehouses
    }

    override fun findById(id: Long): WarehouseResponse {
        return warehouseRepository.findByIdAndDeletedFalse(id)?.let {
            warehouseMapper.fromEntity(it)
        } ?: throw WarehouseNotFoundException()
    }

    override fun update(id: Long, updatedWarehouseRequest: UpdateWarehouse) {
        updatedWarehouseRequest.run {
            var warehouse = warehouseRepository.findByIdAndDeletedFalse(id) ?: throw WarehouseNotFoundException()
            name?.let { it ->
                warehouseRepository.checkByName(it)?.let { throw WarehouseAlreadyExistsException() } ?: run {
                    warehouse.name = it
                }
            }
            active?.let { warehouse.active = active }
            warehouseRepository.save(warehouse)
        }

    }
}


interface EmployeeService {
    fun create(employeeRequest: EmployeeRequest)
    fun delete(id: Long)
    fun findAll(): List<EmployeeResponse>
    fun findById(id: Long): EmployeeResponse
    fun update(id: Long, updatedEmployeeRequest: UpdateEmployee)
}

@Service
class EmployeeServiceImpl(
    private val employeeRepository: EmployeeRepository,
    private val employeeMapper: EmployeeMapper,
    private val warehouseRepository: WarehouseRepository,
) : EmployeeService {
    override fun create(employeeRequest: EmployeeRequest) {
        employeeRepository.checkByName(employeeRequest.name)?.let {
            throw EmployeeAlreadyExistsException()
        } ?: run {
            employeeRepository.checkPhoneNumber(employeeRequest.phone)?.let {
                throw PhoneNumberAlreadyExistsException()
            }
            val warehouse = warehouseRepository.findByIdAndDeletedFalse(employeeRequest.warehouse)
                ?: throw WarehouseNotFoundException()
            if (!warehouse.active) {
                throw WarehouseNotActiveException()
            } else {
                var code = uniqueCode()
                employeeRepository.save(employeeMapper.toEmployee(code, warehouse, employeeRequest))
            }
        }
    }

    // buni relationlari bormi deb tekshirish kerak hali, esdan chiqmasin
    override fun delete(id: Long) {
        employeeRepository.findByIdAndDeletedFalse(id) ?: throw EmployeeNotFoundException()
        employeeRepository.trash(id)
    }

    override fun findAll(): List<EmployeeResponse> {
        return employeeRepository.findAllNotDeleted().map {
            employeeMapper.fromEntity(it)
        }
    }

    override fun findById(id: Long): EmployeeResponse {
        return employeeRepository.findByIdAndDeletedFalse(id)?.let {
            employeeMapper.fromEntity(it)
        } ?: throw EmployeeNotFoundException()
    }

    override fun update(id: Long, updatedEmployeeRequest: UpdateEmployee) {
        updatedEmployeeRequest.run {
            var employee = employeeRepository.findByIdAndDeletedFalse(id) ?: throw EmployeeNotFoundException()
            name?.let { it ->
                employeeRepository.checkByName(it)?.let { throw EmployeeAlreadyExistsException() } ?: run {
                    employee.name = it
                }
            }
            active?.let { employee.active = it }
            lastName?.let { employee.lastName = it }
            phone?.let { employee.phone = it }
            password?.let { employee.password = it }
            role?.let { employee.role = it }
            warehouse?.let {
                warehouseRepository.findByIdAndDeletedFalse(id)?.let { warehouse ->
                    if (warehouse.active) {
                        employee.warehouse = warehouse
                    } else {
                        throw WarehouseNotActiveException()
                    }
                } ?: throw WarehouseNotFoundException()
            }
            employeeRepository.save(employee)
        }
    }
}


interface CategoryService {
    fun create(categoryRequest: CategoryRequest)
    fun findAll(): List<CategoryResponse>
    fun findById(id: Long): CategoryResponse
    fun delete(id: Long)
    fun update(id: Long, updatedCategory: UpdateCategory)
}

@Service
class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository,
    private val categoryMapper: CategoryMapper,
) : CategoryService {
    override fun create(categoryRequest: CategoryRequest) {
        categoryRepository.checkName(categoryRequest.name)?.let {
            throw CategoryAlreadyExistsException()
        } ?: run {
            categoryRepository.save(categoryMapper.toEntity(categoryRequest))
        }
    }

    override fun findAll(): List<CategoryResponse> {
        return categoryRepository.findAllNotDeleted().map {
            categoryMapper.fromEntity(it)
        }
    }

    override fun findById(id: Long): CategoryResponse {
        return categoryRepository.findByIdAndDeletedFalse(id)?.let {
            categoryMapper.fromEntity(it)
        } ?: throw CategoryNotFoundException()
    }

    override fun delete(id: Long) {
        val category = categoryRepository.findByIdAndDeletedFalse(id) ?: throw CategoryNotFoundException()
        if (category.parentId != null) throw CategoryLinkedException()
        else categoryRepository.trash(id)
    }

    override fun update(id: Long, updatedCategory: UpdateCategory) {
        updatedCategory.run {
            var category = categoryRepository.findByIdAndDeletedFalse(id) ?: throw CategoryNotFoundException()
            name?.let { it ->
                categoryRepository.checkName(it)?.let { throw CategoryAlreadyExistsException() } ?: run {
                    category.name = it
                }
            }
            active?.let { category.active = it }
            parentId?.let { it ->
                categoryRepository.findByIdAndDeletedFalse(it)?.let {
                    category.parentId = it.id
                } ?: throw CategoryNotFoundException()
                categoryRepository.save(category)
            }
        }

    }
}

interface UnitOfMeasurementService {
    fun create(unitOfMeasurementRequest: UnitOfMeasurementRequest)
    fun findAll(): List<UnitOfMeasurementResponse>
    fun findById(id: Long): UnitOfMeasurementResponse
    fun delete(id: Long)
    fun update(id: Long, updatedUnitOfMeasurementRequest: UpdateUnitOfMeasurement)
}


@Service
class UnitOfMeasurementServiceImpl(
    private val unitOfMeasurementMapper: UnitOfMeasurementMapper,
    private val unitOfMeasurementRepository: UnitOfMeasurementRepository
) : UnitOfMeasurementService {
    override fun create(unitOfMeasurementRequest: UnitOfMeasurementRequest) {
        unitOfMeasurementRepository.checkName(unitOfMeasurementRequest.name)?.let {
            throw UnitOfMeasurementAlreadyExistsException()
        } ?: run {
            unitOfMeasurementRepository.save(unitOfMeasurementMapper.toEntity(unitOfMeasurementRequest))
        }
    }

    override fun findAll(): List<UnitOfMeasurementResponse> {
        return unitOfMeasurementRepository.findAllNotDeleted().map {
            unitOfMeasurementMapper.fromEntity(it)
        }
    }

    override fun findById(id: Long): UnitOfMeasurementResponse {
        return unitOfMeasurementRepository.findByIdAndDeletedFalse(id)?.let {
            unitOfMeasurementMapper.fromEntity(it)
        } ?: throw UnitOfMeasurementNotFoundException()
    }

    /// reletionlar bolishi mumkin shularni kiyinchalik tekshir
    override fun delete(id: Long) {
        val unitOfMeasurement =
            unitOfMeasurementRepository.findByIdAndDeletedFalse(id) ?: throw UnitOfMeasurementNotFoundException()
        unitOfMeasurementRepository.trash(id)
    }

    override fun update(id: Long, updatedUnitOfMeasurementRequest: UpdateUnitOfMeasurement) {
        updatedUnitOfMeasurementRequest.run {
            var unitOfMeasurement =
                unitOfMeasurementRepository.findByIdAndDeletedFalse(id) ?: throw UnitOfMeasurementNotFoundException()
            name?.let { it ->
                unitOfMeasurementRepository.checkName(it)?.let { throw UnitOfMeasurementAlreadyExistsException() }
                    ?: run {
                        unitOfMeasurement.name = it
                    }
            }
            //reletionlarini kiyin tekshirish kerak
            active?.let { it ->
                unitOfMeasurement.active = it
            }
        }
    }
}

interface SupplierService {
    fun create(supplierRequest: SupplierRequest)
    fun findAll(): List<SupplierResponse>
    fun findById(id: Long): SupplierResponse
    fun delete(id: Long)
    fun update(id: Long, updatedSupplier: UpdateSupplier)
}

@Service
class SupplierServiceImpl(
    private val supplierRepository: SupplierRepository,
    private val supplierMapper: SupplierMapper
) : SupplierService {
    override fun create(supplierRequest: SupplierRequest) {
        supplierRepository.checkName(supplierRequest.name)?.let {
            throw SupplierAlreadyExistsException()
        } ?: run {
            supplierRepository.checkPhoneNumber(supplierRequest.phone)?.let {
                throw PhoneNumberAlreadyExistsException()
            }
            supplierRepository.save(supplierMapper.toEntity(supplierRequest))
        }
    }

    override fun findAll(): List<SupplierResponse> {
        return supplierRepository.findAllNotDeleted().map {
            supplierMapper.fromEntity(it)
        }
    }

    override fun findById(id: Long): SupplierResponse {
        return supplierRepository.findByIdAndDeletedFalse(id)?.let {
            supplierMapper.fromEntity(it)
        } ?: throw SupplierNotFoundException()
    }

    //reletionlari mavjudmi deb tekshirish kerak kiyinroq
    override fun delete(id: Long) {
        supplierRepository.findByIdAndDeletedFalse(id) ?: throw SupplierNotFoundException()
        supplierRepository.trash(id)
    }

    override fun update(id: Long, updatedSupplier: UpdateSupplier) {
        updatedSupplier.run {
            var supplierResponse = supplierRepository.findByIdAndDeletedFalse(id) ?: throw SupplierNotFoundException()
            name?.let { it ->
                supplierRepository.checkName(it)?.let {
                    throw SupplierAlreadyExistsException()
                } ?: run {
                    supplierResponse.name = it
                }
            }
            phone?.let { phone ->
                supplierRepository.checkPhoneNumber(phone)?.let {
                    throw PhoneNumberAlreadyExistsException()
                } ?: run { supplierResponse.phone = phone }
            }
            supplierRepository.save(supplierResponse)
        }
    }
}

interface TransactionService {
    fun buyProductInWarehouse(buyTransactionRequest: BuyTransactionRequest)

    fun productTransaction(transactionRequest: TransactionRequest)
}


@Service
class TransactionServiceImpl(
    private val transactionRepository: TransactionRepository,
    private val warehouseRepository: WarehouseRepository,
    private val productRepository: ProductRepository,
    private val supplierRepository: SupplierRepository,
    private val transactionMapper: TransactionMapper,
    private val employeeRepository: EmployeeRepository,
    private val transactionItemRepository: TransactionItemRepository,
    private val warehouseGoodsRepository: WarehouseGoodsRepository,
) : TransactionService {
    @Transactional
    override fun buyProductInWarehouse(buyTransactionRequest: BuyTransactionRequest) {
        val warehouse =
            warehouseRepository.checkWarehouse(buyTransactionRequest.warehouseId) ?: throw WarehouseNotFoundException()
        val supplier = supplierRepository.findByIdAndDeletedFalse(buyTransactionRequest.supplierId)
            ?: throw SupplierNotFoundException()
        val employee =
            employeeRepository.checkActiveById(buyTransactionRequest.employeeId) ?: throw EmployeeNotFoundException()
        val transactionItems = buyTransactionRequest.transactionItem
        val transaction = transactionMapper.transactionToEntity(
            buyTransactionRequest,
            warehouse,
            employee,
            supplier,
            uniqueCode()
        )
        transactionItems.forEach { item ->
            val product = productRepository.findByIdAndDeletedFalse(item.productId) ?: throw ProductNotFoundException()
            transactionItemRepository.save(transactionMapper.buyTransactionItemToEntity(item, transaction, product))
            warehouseGoodsRepository.checkProductName(product.name)?.let { newWarehouseGoods ->
                newWarehouseGoods.product = product
                newWarehouseGoods.warehouse = warehouse
                newWarehouseGoods.unitOfMeasurement = product.unitOfMeasure
                newWarehouseGoods.amount = item.amount
                newWarehouseGoods.balance = item.sellPrice
                warehouseGoodsRepository.save(newWarehouseGoods)
            } ?: run {
                val warehouseGoods = WarehouseGoods(
                    productName = product.name,
                    warehouse = warehouse,
                    product = product,
                    unitOfMeasurement = product.unitOfMeasure,
                    balance = item.sellPrice,
                    amount = item.amount
                )
                warehouseGoodsRepository.save(warehouseGoods)
            }
        }
        transactionRepository.save(transaction)
    }

    @Transactional
    override fun productTransaction(transactionRequest: TransactionRequest) {
        val warehouse = warehouseRepository.findByIdAndDeletedFalse(transactionRequest.warehouseId)
            ?: throw WarehouseNotFoundException()
        val supplier = supplierRepository.findByIdAndDeletedFalse(transactionRequest.supplierId)
            ?: throw SupplierNotFoundException()
        if (transactionRequest.transactionType.equals(TransactionType.SALE)) {
            val transactionItems = transactionRequest.transactionItem
            val transaction = Transaction(
                date = LocalDate.now(),
                warehouse = warehouse,
                employee = null,
                supplier = supplier,
                faktura = transactionRequest.faktura,
                uniqueCode = uniqueCode()
            )
            if (transactionRequest.transactionType.equals(TransactionType.SALE)) {
                transactionItems.forEach { item ->
                    val product =
                        productRepository.findByIdAndDeletedFalse(item.productId) ?: throw ProductNotFoundException()
                    warehouseGoodsRepository.checkProductName(product.name) ?: throw WarehouseNotFoundException()
                    warehouseGoodsRepository.checkProductAmount(item.price)?.let { it ->
                        it.balance = it.balance.subtract(item.amount)
                        warehouseGoodsRepository.save(it)
                    } ?: throw ProductPriceNotFoundException()
                    val transactionItem =
                        transactionMapper.transactionItemToEntity(transactionRequest, item, transaction, product)
                    transactionItemRepository.save(transactionItem)
                }
                if (transactionRequest.transactionType.equals(TransactionType.DEFECTIVE)) {
                    transactionItems.forEach { item ->
                        val product = productRepository.findByIdAndDeletedFalse(item.productId)
                            ?: throw ProductNotFoundException()
                        val transactionItem =
                            transactionMapper.transactionItemToEntity(transactionRequest, item, transaction, product)
                        transactionItemRepository.save(transactionItem)
                    }
                }
                if (transactionRequest.transactionType.equals(TransactionType.RETURN_SUPPLIER)) {
                    transactionItems.forEach { item ->
                        val product = productRepository.findByIdAndDeletedFalse(item.productId)
                            ?: throw ProductNotFoundException()
                        warehouseGoodsRepository.checkProductName(product.name)
                            ?: throw WarehouseNotFoundException()
                        warehouseGoodsRepository.checkProductAmount(item.price)?.let { it ->
                            it.balance = it.balance.add(item.amount)
                            warehouseGoodsRepository.save(it)
                        } ?: run {
                            val warehouseGoods = WarehouseGoods(
                                productName = product.name,
                                warehouse = warehouse,
                                product = product,
                                unitOfMeasurement = product.unitOfMeasure,
                                balance = item.price,
                                amount = item.amount
                            )
                            warehouseGoodsRepository.save(warehouseGoods)
                        }
                        val transactionItem =
                            transactionMapper.transactionItemToEntity(transactionRequest, item, transaction, product)
                        transactionItemRepository.save(transactionItem)
                    }
                }
                transactionRepository.save(transaction)
            }
        }
    }
}

interface DashboardService {
    fun dailyBuy(date: LocalDate): BigDecimal
    fun expirationDate(date: LocalDate): List<TransactionItemTop>
    fun dailyBuyTopProduct(date: LocalDate): TransactionItemTop
}

@Service
class DashboardServiceImpl(
    private val transactionItemRepository: TransactionItemRepository,
    private val dashboardMapper: DashboardMapper
) : DashboardService {
    override fun dailyBuy(date: LocalDate): BigDecimal {
        val totalBalance = transactionItemRepository.totalPriceByDate(date) ?: throw TransactionNotFoundException()
        return totalBalance
    }

    override fun dailyBuyTopProduct(date: LocalDate): TransactionItemTop {
        val totalBalance = transactionItemRepository.maxTotalAmount(date) ?: throw TransactionNotFoundException()
        return dashboardMapper.fromEntity(totalBalance)
    }

    override fun expirationDate(date: LocalDate): List<TransactionItemTop> {
        val transactions = transactionItemRepository.findByDateBetween(date, date.minusDays(3))
        return transactions.map {
            dashboardMapper.fromEntity(it)
        }
    }
}






//A.add(B)        = A + B
//A.subtract(B)   = A - B
//A.multiply(B)   = A * B
//A.divide(B)     = A / B

/*
//@Service
//class CurrencyServiceImpl(
//    private val currencyTypeRepository: CurrencyTypeRepository,
//    private val currencyTypeMapper: CurrencyTypeMapper
//) : CurrencyTypeService {
//    override fun create(currencyTypeRequest: CurrencyTypeRequest) {
//        currencyTypeRepository.checkName(currencyTypeRequest.name)?.let {
//            throw CurrencyTypeAlreadyExistsException()
//        } ?: run {
//            currencyTypeRepository.save(currencyTypeMapper.toEntity(currencyTypeRequest))
//        }
//    }
//
//    override fun findAll(): List<CurrencyTypeResponse> {
//        return currencyTypeRepository.findAllNotDeleted().map {
//            currencyTypeMapper.fromEntity(it)
//        }
//    }
//
//    override fun findById(id: Long): CurrencyTypeResponse {
//        return currencyTypeRepository.findByIdAndDeletedFalse(id)?.let {
//            currencyTypeMapper.fromEntity(it)
//        } ?: throw CurrencyTypeNotFoundException()
//    }
//
//    override fun delete(id: Long) {
//        var currencyType = currencyTypeRepository.findByIdAndDeletedFalse(id) ?: throw CurrencyTypeNotFoundException()
//        currencyTypeRepository.trash(id)
//    }
//
//    override fun update(id: Long, updatedCurrencyType: UpdateCurrencyType) {
//        updatedCurrencyType.run {
//            var currencyTypeRequest =
//                currencyTypeRepository.findByIdAndDeletedFalse(id) ?: throw CurrencyTypeNotFoundException()
//            name?.let { it ->
//                currencyTypeRepository.checkName(name)?.let {
//                    throw CurrencyTypeAlreadyExistsException()
//                } ?: run {
//                    currencyTypeRequest.name = it
//                }
//            }
//            active?.let { currencyTypeRequest.active = it }
//            currencyTypeRepository.save(currencyTypeRequest)
//        }
//    }
//}*/