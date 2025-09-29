/**
 * The CashRegister class holds the logic for performing transactions.
 *
 * @param change The change that the CashRegister is holding.
 */
class CashRegister(private val change: Change) {
    /**
     * Performs a transaction for a product/products with a certain price and a given amount.
     *
     * @param price The price of the product(s).
     * @param amountPaid The amount paid by the shopper.
     *
     * @return The change for the transaction.
     *
     * @throws TransactionException If the transaction cannot be performed.
     */
    fun performTransaction(price: Long, amountPaid: Change): Change {
        //Considering price to be in cents (minorValue)

        // Check if the amount paid is sufficient to cover the price
        if(price > amountPaid.total){
            throw TransactionException("Insufficient funds")
        }

        // Calculating the change required
        val changeRequired = amountPaid.total - price

        // Add the amount paid to the existing change (Cash Register)
        change.addChange(amountPaid)

        return makeChange(changeRequired.toInt())
    }

    private fun makeChange(amount: Int): Change {
        val changeToGive = Change()
        var remainingAmount = amount

        for(element in change.getElements()){
            if(remainingAmount == 0){ //Exit loop when remainingAmount becomes 0
                break
            }
            if(element.minorValue > remainingAmount) { //Skip elements with minorValue greater than remainingAmount
                continue
            }

            val elementCount = change.getCount(element)
            val elementNeededCount = remainingAmount / element.minorValue
            val toGiveCount = minOf(elementCount, elementNeededCount)

            //Add the elements to the changeToGive change and update the remainingAmount
            if(toGiveCount > 0){
                changeToGive.add(element, toGiveCount)
                remainingAmount -= toGiveCount * element.minorValue
            }
        }

        if(remainingAmount > 0){
            throw TransactionException("Insufficient change")
        }

        return changeToGive
    }

    class TransactionException(message: String, cause: Throwable? = null) : Exception(message, cause)
}
