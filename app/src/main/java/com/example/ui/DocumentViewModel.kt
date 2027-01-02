package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CatalogProduct
import com.example.data.model.DiscountType
import com.example.data.model.DocumentLanguage
import com.example.data.model.DocumentRecord
import com.example.data.model.DocumentTotals
import com.example.data.model.DocumentType
import com.example.data.model.LineItem
import com.example.data.model.PaymentMethod
import com.example.data.model.VatMode
import com.example.data.model.ZatcaTlvData
import com.example.data.repository.CatalogRepository
import com.example.data.repository.DocumentRepository
import com.example.domain.LocalizedStrings
import com.example.domain.VatCalculator
import com.example.domain.ZatcaQrGenerator
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class AppTab { EDITOR, PREVIEW, ARCHIVE }

enum class ArchiveFilter { ALL, QUOTATIONS, RECEIPTS }

data class MainUiState(
    val currentTab: AppTab = AppTab.EDITOR,
    val document: DocumentRecord = DocumentRecord(),
    val totals: DocumentTotals = VatCalculator.calculate(DocumentRecord()),
    val zatcaTlv: ZatcaTlvData = ZatcaQrGenerator.buildTlvData(DocumentRecord(), VatCalculator.calculate(DocumentRecord())),
    val savedDocuments: List<DocumentRecord> = emptyList(),
    val catalogProducts: List<CatalogProduct> = emptyList(),
    val archiveFilter: ArchiveFilter = ArchiveFilter.ALL,
    val showZatcaInspector: Boolean = false,
    val sellerSectionExpanded: Boolean = false,
    val isSavedCurrent: Boolean = false
)

class DocumentViewModel(
    private val repository: DocumentRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val initialDoc = createBlankDocument(DocumentType.QUOTATION)
    private val _currentDoc = MutableStateFlow(initialDoc)
    private val _currentTab = MutableStateFlow(AppTab.EDITOR)
    private val _archiveFilter = MutableStateFlow(ArchiveFilter.ALL)
    private val _showZatcaInspector = MutableStateFlow(false)
    private val _sellerSectionExpanded = MutableStateFlow(false)
    private val _isSavedCurrent = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val savedDocuments: StateFlow<List<DocumentRecord>> = repository.documents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val catalogProducts: StateFlow<List<CatalogProduct>> = catalogRepository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<MainUiState> = combine(
        _currentTab,
        _currentDoc,
        combine(savedDocuments, catalogProducts) { docs, prods -> docs to prods },
        _archiveFilter,
        combine(_showZatcaInspector, _sellerSectionExpanded, _isSavedCurrent) { a, b, c -> Triple(a, b, c) }
    ) { tab, doc, lists, filter, flags ->
        val totals = VatCalculator.calculate(doc)
        val tlv = ZatcaQrGenerator.buildTlvData(doc, totals)
        MainUiState(
            currentTab = tab,
            document = doc,
            totals = totals,
            zatcaTlv = tlv,
            savedDocuments = lists.first,
            catalogProducts = lists.second,
            archiveFilter = filter,
            showZatcaInspector = flags.first,
            sellerSectionExpanded = flags.second,
            isSavedCurrent = flags.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = run {
            val t = VatCalculator.calculate(initialDoc)
            MainUiState(
                document = initialDoc,
                totals = t,
                zatcaTlv = ZatcaQrGenerator.buildTlvData(initialDoc, t)
            )
        }
    )

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setArchiveFilter(filter: ArchiveFilter) {
        _archiveFilter.value = filter
    }

    fun toggleSellerSection() {
        _sellerSectionExpanded.update { !it }
    }

    fun setZatcaInspectorVisible(visible: Boolean) {
        _showZatcaInspector.value = visible
    }

    private fun updateDoc(transform: (DocumentRecord) -> DocumentRecord) {
        _currentDoc.update { transform(it).copy(updatedAtMillis = System.currentTimeMillis()) }
        _isSavedCurrent.value = false
    }

    fun setDocumentType(newType: DocumentType) {
        val current = _currentDoc.value
        if (current.type == newType) return
        if (newType == DocumentType.MONEY_RECEIPT && current.type == DocumentType.QUOTATION) {
            convertQuotationToReceipt()
        } else {
            val prefix = if (newType == DocumentType.QUOTATION) "QT" else "MR"
            val updatedNo = current.documentNumber
                .replaceFirst(Regex("^(QT|MR)-"), "$prefix-")
                .ifBlank { generateDocNumber(newType) }
            updateDoc {
                it.copy(
                    type = newType,
                    documentNumber = updatedNo
                )
            }
        }
    }

    /**
     * One-click conversion from Quotation to Money Receipt:
     * preserves all seller/client details, line items, VAT mode & amounts,
     * links the original quotation number, generates a fresh MR number,
     * sets today's payment date, and persists both records cleanly on-device.
     */
    fun convertQuotationToReceipt(sourceDoc: DocumentRecord = _currentDoc.value) {
        val today = todayDate()
        val nowIso = nowIsoUtc()
        val receiptNo = if (sourceDoc.documentNumber.startsWith("QT-")) {
            sourceDoc.documentNumber.replaceFirst("QT-", "MR-")
        } else {
            generateDocNumber(DocumentType.MONEY_RECEIPT)
        }

        val receipt = sourceDoc.copy(
            id = UUID.randomUUID().toString(),
            type = DocumentType.MONEY_RECEIPT,
            documentNumber = receiptNo,
            linkedQuotationNumber = sourceDoc.documentNumber,
            issueDate = today,
            validUntilOrPaymentDate = today,
            issueTimestampIso = nowIso,
            updatedAtMillis = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.save(sourceDoc)
            repository.save(receipt)
            _currentDoc.value = receipt
            _isSavedCurrent.value = true
            _currentTab.value = AppTab.EDITOR
            val s = LocalizedStrings.of(receipt.language)
            _messages.tryEmit(s.convertedToast(receiptNo))
        }
    }

    fun newBlankDocument(type: DocumentType = DocumentType.QUOTATION) {
        val currentLang = _currentDoc.value.language
        _currentDoc.value = createBlankDocument(type, currentLang)
        _isSavedCurrent.value = false
        _currentTab.value = AppTab.EDITOR
        _messages.tryEmit(LocalizedStrings.of(currentLang).blankReadyToast(type))
    }

    fun saveCurrentDocument() {
        val snapshot = _currentDoc.value
        viewModelScope.launch {
            repository.save(snapshot)
            _isSavedCurrent.value = true
            _messages.tryEmit(LocalizedStrings.of(snapshot.language).savedToast(snapshot.documentNumber))
        }
    }

    fun loadDocument(record: DocumentRecord, openPreview: Boolean = false) {
        _currentDoc.value = record
        _isSavedCurrent.value = true
        _sellerSectionExpanded.value = record.sellerName.isNotBlank() || record.sellerVatNumber.isNotBlank()
        _currentTab.value = if (openPreview) AppTab.PREVIEW else AppTab.EDITOR
    }

    fun deleteDocument(id: String) {
        val lang = _currentDoc.value.language
        viewModelScope.launch {
            repository.delete(id)
            _messages.tryEmit(LocalizedStrings.of(lang).deletedToast)
        }
    }

    fun updateDocumentNumber(v: String) = updateDoc { it.copy(documentNumber = v) }
    fun updateLinkedQuoteNumber(v: String) = updateDoc { it.copy(linkedQuotationNumber = v) }
    fun updateIssueDate(v: String) = updateDoc { it.copy(issueDate = v) }
    fun updateValidOrPaidDate(v: String) = updateDoc { it.copy(validUntilOrPaymentDate = v) }

    fun updateSellerName(v: String) = updateDoc { it.copy(sellerName = v) }
    fun updateSellerVat(v: String) = updateDoc { it.copy(sellerVatNumber = v) }
    fun updateSellerCr(v: String) = updateDoc { it.copy(sellerCrNumber = v) }
    fun updateSellerAddress(v: String) = updateDoc { it.copy(sellerAddress = v) }
    fun updateSellerPhone(v: String) = updateDoc { it.copy(sellerPhone = v) }

    fun updateClientName(v: String) = updateDoc { it.copy(clientName = v) }
    fun updateClientVat(v: String) = updateDoc { it.copy(clientVatNumber = v) }
    fun updateClientAddress(v: String) = updateDoc { it.copy(clientAddress = v) }
    fun updateClientPhone(v: String) = updateDoc { it.copy(clientPhone = v) }

    fun setVatMode(mode: VatMode) = updateDoc { it.copy(vatMode = mode) }
    fun setVatRate(rate: Double) = updateDoc { it.copy(vatRatePercent = rate) }
    fun setDiscountType(type: DiscountType) = updateDoc { it.copy(discountType = type) }
    fun updateDiscountText(v: String) = updateDoc { it.copy(discountText = v) }

    fun setPaymentMethod(method: PaymentMethod) = updateDoc { it.copy(paymentMethod = method) }
    fun updatePaymentReference(v: String) = updateDoc { it.copy(paymentReference = v) }
    fun updateNotes(v: String) = updateDoc { it.copy(notes = v) }

    fun setLanguage(lang: DocumentLanguage) = updateDoc { it.copy(language = lang) }
    fun setShowZatcaQr(show: Boolean) = updateDoc { it.copy(showZatcaQr = show) }
    fun setQrPlaceholderWhenEmpty(enabled: Boolean) = updateDoc { it.copy(qrPlaceholderWhenEmpty = enabled) }
    fun setShowSignatureLines(show: Boolean) = updateDoc { it.copy(showSignatureLines = show) }

    fun addLineItem() {
        updateDoc { doc ->
            doc.copy(items = doc.items + LineItem())
        }
    }

    fun removeLineItem(id: String) {
        updateDoc { doc ->
            val next = doc.items.filterNot { it.id == id }
            doc.copy(items = if (next.isEmpty()) listOf(LineItem()) else next)
        }
    }

    fun updateLineItem(id: String, transform: (LineItem) -> LineItem) {
        updateDoc { doc ->
            doc.copy(items = doc.items.map { if (it.id == id) transform(it) else it })
        }
    }

    fun applyCatalogProductToLine(lineId: String, product: CatalogProduct) {
        updateLineItem(lineId) { line ->
            line.copy(
                description = product.displayDescription(),
                unit = product.unit.ifBlank { "Pcs" },
                unitPriceText = product.defaultPriceText.ifBlank { line.unitPriceText }
            )
        }
    }

    fun saveCatalogProduct(product: CatalogProduct) {
        val lang = _currentDoc.value.language
        viewModelScope.launch {
            catalogRepository.save(product)
            _messages.tryEmit(LocalizedStrings.of(lang).productSavedToast(product.modelName.trim()))
        }
    }

    fun deleteCatalogProduct(id: String) {
        val lang = _currentDoc.value.language
        viewModelScope.launch {
            catalogRepository.delete(id)
            _messages.tryEmit(LocalizedStrings.of(lang).productDeletedToast)
        }
    }

    fun notifyMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    private fun createBlankDocument(
        type: DocumentType,
        language: DocumentLanguage = DocumentLanguage.ENGLISH
    ): DocumentRecord {
        val today = todayDate()
        return DocumentRecord(
            id = UUID.randomUUID().toString(),
            type = type,
            documentNumber = generateDocNumber(type),
            issueDate = today,
            validUntilOrPaymentDate = if (type == DocumentType.MONEY_RECEIPT) today else "",
            issueTimestampIso = nowIsoUtc(),
            items = listOf(LineItem()),
            vatMode = VatMode.EXCLUSIVE,
            vatRatePercent = 15.0,
            paymentMethod = PaymentMethod.MADA,
            language = language,
            showZatcaQr = true,
            qrPlaceholderWhenEmpty = true,
            showSignatureLines = true
        )
    }

    private fun generateDocNumber(type: DocumentType): String {
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
        return "${type.code}-$year-$suffix"
    }

    private fun todayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private fun nowIsoUtc(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }

    class Factory(
        private val repository: DocumentRepository,
        private val catalogRepository: CatalogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DocumentViewModel(repository, catalogRepository) as T
        }
    }
}
