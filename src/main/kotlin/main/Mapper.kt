import org.springframework.stereotype.Component
import java.time.LocalDate


@Component
class WarehouseMapper {
    fun toEntity(warehouseRequest: WarehouseRequest): Warehouse {
        return warehouseRequest.run {
            Warehouse(
                name = name,
                active = active
            )
        }
    }

    fun fromEntity(warehouse: Warehouse): WarehouseResponse {
        return warehouse.run {
            WarehouseResponse(
                id = id!!,
                name = name,
                active = active
            )
        }
    }
}

@Component
class EmployeeMapper() {
    fun toEmployee(code: Long, warehouse: Warehouse, employeeRequest: EmployeeRequest): Employee {
        employeeRequest.run {
            return Employee(
                name = name,
                lastName = lastName,
                phone = phone,
                employeeCode = code,
                password = password,
                warehouse = warehouse,
                active = active,
                role = role
            )
        }
    }

    fun fromEntity(employee: Employee): EmployeeResponse {
        employee.run {
            return EmployeeResponse(
                id = id!!,
                name = name,
                lastName = lastName,
                phone = phone,
                password = password,
                warehouse_id = warehouse.id!!,
                active = active,
                employeeCode = employeeCode!!,
                role = role
            )
        }
    }
}


@Component
class CategoryMapper() {
    fun toEntity(categoryRequest: CategoryRequest): Category {
        categoryRequest.run {
            return Category(
                name = name,
                parentId = parentId,
                active = active
            )
        }
    }

    fun fromEntity(category: Category): CategoryResponse {
        category.run {
            return CategoryResponse(
                id = id!!,
                name = name,
                parentId = parentId,
                active = active
            )
        }
    }
}

@Component
class UnitOfMeasurementMapper() {
    fun toEntity(unitOfMeasurementRequest: UnitOfMeasurementRequest): UnitOfMeasurement {
        unitOfMeasurementRequest.run {
            return UnitOfMeasurement(
                name = name,
                calculation = calculation,
                active = active
            )
        }
    }

    fun fromEntity(unitOfMeasurement: UnitOfMeasurement): UnitOfMeasurementResponse {
        unitOfMeasurement.run {
            return UnitOfMeasurementResponse(
                id = id!!,
                name = name,
                active = active
            )
        }
    }
}


@Component
class SupplierMapper {
    fun toEntity(supplierRequest: SupplierRequest): Supplier {
        supplierRequest.run {
            return Supplier(
                name = name,
                phone = phone
            )
        }
    }

    fun fromEntity(supplier: Supplier): SupplierResponse {
        supplier.run {
            return SupplierResponse(
                id = id!!,
                name = name,
                phone = phone
            )
        }
    }
}

@Component
class TransactionMapper() {
    fun transactionToEntity(
        transactionRequest: BuyTransactionRequest, warehouse: Warehouse, employee: Employee,
        supplier: Supplier, uniqueCode: Long
    ): Transaction {
        transactionRequest.run {
            return Transaction(
                date = LocalDate.now(),
                warehouse = warehouse,
                employee = employee,
                supplier = supplier,
                faktura = faktura,
                uniqueCode = uniqueCode
            )
        }
    }

    fun buyTransactionItemToEntity(buyTransactionItemRequest: BuyTransactionItemRequest, transaction: Transaction,
                                   product: Product): TransactionItem {
        buyTransactionItemRequest.run {
            return TransactionItem(
                transaction = transaction,
                type = transactionType,
                product = product,
                amount = amount,
                price = price.multiply(amount),
                sellPrice = sellPrice,
                expirationDate = expirationDate,
                date = LocalDate.now(),
            )
        }
    }

    fun transactionItemToEntity(transactionRequest: TransactionRequest, transactionItemRequest: TransactionItemRequest, transaction: Transaction,
                                product: Product): TransactionItem {
        transactionItemRequest.run {
            return TransactionItem(
                transaction = transaction,
                type = transactionRequest.transactionType,
                product = product,
                amount = amount,
                price = price,
                sellPrice = null,
                expirationDate = null,
                date = LocalDate.now(),
            )
        }
    }

}

@Component
class DashboardMapper() {
    fun fromEntity(transactionItem: TransactionItem): TransactionItemTop {
        transactionItem.run {
            return TransactionItemTop(
                productId = product.id!!,
                expirationDate = expirationDate!!,
                price = price
            )
        }
    }
}



