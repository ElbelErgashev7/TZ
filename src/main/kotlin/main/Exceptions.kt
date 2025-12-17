import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler



@ControllerAdvice
class ExceptionHandler(private val errorMessageSource: ResourceBundleMessageSource) {
    @ExceptionHandler(DemoExceptionHandler::class)
    fun handleAccountException(exception: DemoExceptionHandler): ResponseEntity<BaseMessage> {
        return ResponseEntity.badRequest().body(exception.getErrorMessage(errorMessageSource))
    }
}

sealed class DemoExceptionHandler() : RuntimeException() {
    abstract fun errorCode(): ErrorCodes
    open fun getArguments(): Array<Any?>? = null


    fun getErrorMessage(resourceBundleMessageSource: ResourceBundleMessageSource): BaseMessage {
        val message = try {
            resourceBundleMessageSource.getMessage(
                errorCode().name, getArguments(), LocaleContextHolder.getLocale()
            )
        } catch (e: Exception) {
            e.message
        }

        return BaseMessage(errorCode().code, message)
    }
}

class WarehouseAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.WAREHOUSE_ALREADY_EXISTS
}

class WarehouseNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.WAREHOUSE_NOT_FOUND
}

class WarehouseNotActiveException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.WAREHOUSE_NOT_ACTIVE
}

class EmployeeNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.EMPLOYEE_NOT_FOUND
}

class EmployeeAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.EMPLOYEE_ALREADY_EXISTS
}

class EmployeeIsTiedToIdException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.EMPLOYEE_IS_TIED_TO_ID
}

class CategoryNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.CATEGORY_NOT_FOUND
}

class CategoryAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.CATEGORY_ALREADY_EXISTS
}

class CategoryLinkedException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.CATEGORY_LINKED
}

class UnitOfMeasurementNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.UNIT_OF_MEASUREMENT_NOT_FOUND
}

class UnitOfMeasurementAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.UNIT_OF_MEASUREMENT_ALREADY_EXISTS
}

class CurrencyTypeAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.CURRENCY_TYPE_ALREADY_EXISTS
}

class CurrencyTypeNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.CURRENCY_TYPE_NOT_FOUND
}

class SupplierNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.SUPPLIER_NOT_FOUND
}

class SupplierAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.SUPPLIER_ALREADY_EXISTS
}

class PhoneNumberAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.PHONE_NUMBER_ALREADY_EXISTS
}

class ProductAlreadyExistsException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.PRODUCT_ALREADY_EXISTS
}

class ProductNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.PRODUCT_NOT_FOUND
}


class ProductPriceNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.PRODUCT_PRICE_NOT_ENOUGH
}

class TransactionNotFoundException : DemoExceptionHandler() {
    override fun errorCode() = ErrorCodes.TRANSACTION_NOT_FOUND
}

