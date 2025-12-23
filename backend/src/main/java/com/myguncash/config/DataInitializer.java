package com.myguncash.config;

import com.myguncash.entity.*;
import com.myguncash.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final CompanyRepository companyRepository;
    private final AccountRepository accountRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final JobRepository jobRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SalesInvoiceRepository salesInvoiceRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    @Transactional
    public void run(String... args) {
        // 检查是否已有数据
        if (companyRepository.count() > 0) {
            System.out.println("数据已存在，跳过初始化");
            return;
        }

        System.out.println("开始初始化测试数据...");

        // 1. 创建企业
        Company company = new Company();
        company.setName("测试企业有限公司");
        company.setScale("中型企业");
        company.setRegisteredCapital(1000000.0);
        company = companyRepository.save(company);
        System.out.println("创建企业: " + company.getName());

        // 2. 创建会计科目
        @SuppressWarnings("unused")
        Account cashAccount = createAccount("1001", "库存现金", Account.AccountType.ASSET, null);
        Account bankAccount = createAccount("1002", "银行存款", Account.AccountType.ASSET, null);
        Account accountsReceivable = createAccount("1122", "应收账款", Account.AccountType.ASSET, null);
        Account inventory = createAccount("1405", "库存商品", Account.AccountType.ASSET, null);
        
        Account accountsPayable = createAccount("2202", "应付账款", Account.AccountType.LIABILITY, null);
        @SuppressWarnings("unused")
        Account taxPayable = createAccount("2221", "应交税费", Account.AccountType.LIABILITY, null);
        
        @SuppressWarnings("unused")
        Account capital = createAccount("4001", "实收资本", Account.AccountType.EQUITY, null);
        @SuppressWarnings("unused")
        Account retainedEarnings = createAccount("4103", "未分配利润", Account.AccountType.EQUITY, null);
        
        Account salesRevenue = createAccount("6001", "主营业务收入", Account.AccountType.REVENUE, null);
        Account otherRevenue = createAccount("6051", "其他业务收入", Account.AccountType.REVENUE, null);
        
        @SuppressWarnings("unused")
        Account costOfSales = createAccount("6401", "主营业务成本", Account.AccountType.EXPENSE, null);
        Account operatingExpense = createAccount("6601", "管理费用", Account.AccountType.EXPENSE, null);
        Account salaryExpense = createAccount("6602", "职工薪酬", Account.AccountType.EXPENSE, null);
        Account travelExpense = createAccount("6603", "差旅费", Account.AccountType.EXPENSE, null);
        
        System.out.println("创建会计科目完成");

        // 3. 创建供应商
        Supplier supplier1 = new Supplier();
        supplier1.setName("北京供应商A");
        supplier1.setCode("SUP001");
        supplier1.setContact("张经理");
        supplier1.setPhone("010-12345678");
        supplier1.setEmail("supplierA@example.com");
        supplier1.setAddress("北京市朝阳区");
        supplier1.setAccount(accountsPayable);
        supplier1 = supplierRepository.save(supplier1);

        Supplier supplier2 = new Supplier();
        supplier2.setName("上海供应商B");
        supplier2.setCode("SUP002");
        supplier2.setContact("李经理");
        supplier2.setPhone("021-87654321");
        supplier2.setEmail("supplierB@example.com");
        supplier2.setAddress("上海市浦东新区");
        supplier2.setAccount(accountsPayable);
        supplier2 = supplierRepository.save(supplier2);
        System.out.println("创建供应商完成");

        // 4. 创建客户
        Customer customer1 = new Customer();
        customer1.setName("深圳客户A");
        customer1.setCode("CUS001");
        customer1.setContact("王经理");
        customer1.setPhone("0755-11111111");
        customer1.setEmail("customerA@example.com");
        customer1.setAddress("深圳市南山区");
        customer1.setAccount(accountsReceivable);
        customer1 = customerRepository.save(customer1);

        Customer customer2 = new Customer();
        customer2.setName("广州客户B");
        customer2.setCode("CUS002");
        customer2.setContact("赵经理");
        customer2.setPhone("020-22222222");
        customer2.setEmail("customerB@example.com");
        customer2.setAddress("广州市天河区");
        customer2.setAccount(accountsReceivable);
        customer2 = customerRepository.save(customer2);
        System.out.println("创建客户完成");

        // 5. 创建员工
        Employee employee1 = new Employee();
        employee1.setName("张三");
        employee1.setCode("EMP001");
        employee1.setPhone("13800138001");
        employee1.setEmail("zhangsan@example.com");
        employee1.setDepartment("销售部");
        employee1 = employeeRepository.save(employee1);

        Employee employee2 = new Employee();
        employee2.setName("李四");
        employee2.setCode("EMP002");
        employee2.setPhone("13800138002");
        employee2.setEmail("lisi@example.com");
        employee2.setDepartment("财务部");
        employee2 = employeeRepository.save(employee2);

        Employee employee3 = new Employee();
        employee3.setName("王五");
        employee3.setCode("EMP003");
        employee3.setPhone("13800138003");
        employee3.setEmail("wangwu@example.com");
        employee3.setDepartment("行政部");
        employee3 = employeeRepository.save(employee3);
        System.out.println("创建员工完成");

        // 6. 创建项目
        Job job1 = new Job();
        job1.setName("项目A");
        job1.setCode("JOB001");
        job1.setDescription("重要客户项目");
        job1 = jobRepository.save(job1);

        Job job2 = new Job();
        job2.setName("项目B");
        job2.setCode("JOB002");
        job2.setDescription("新产品开发项目");
        job2 = jobRepository.save(job2);
        System.out.println("创建项目完成");

        // 7. 创建分录示例
        JournalEntry entry1 = new JournalEntry();
        entry1.setEntryNumber("JE001");
        entry1.setEntryDate(LocalDate.now().minusDays(10));
        entry1.setDescription("收到客户货款");
        JournalEntryLine line1 = new JournalEntryLine();
        line1.setJournalEntry(entry1);
        line1.setAccount(bankAccount);
        line1.setDebitAmount(new BigDecimal("50000.00"));
        line1.setCreditAmount(BigDecimal.ZERO);
        line1.setDescription("银行存款增加");
        JournalEntryLine line2 = new JournalEntryLine();
        line2.setJournalEntry(entry1);
        line2.setAccount(accountsReceivable);
        line2.setDebitAmount(BigDecimal.ZERO);
        line2.setCreditAmount(new BigDecimal("50000.00"));
        line2.setDescription("应收账款减少");
        entry1.setLines(Arrays.asList(line1, line2));
        entry1.setStatus(JournalEntry.EntryStatus.POSTED);
        journalEntryRepository.save(entry1);

        JournalEntry entry2 = new JournalEntry();
        entry2.setEntryNumber("JE002");
        entry2.setEntryDate(LocalDate.now().minusDays(5));
        entry2.setDescription("支付供应商货款");
        JournalEntryLine line3 = new JournalEntryLine();
        line3.setJournalEntry(entry2);
        line3.setAccount(accountsPayable);
        line3.setDebitAmount(new BigDecimal("30000.00"));
        line3.setCreditAmount(BigDecimal.ZERO);
        line3.setDescription("应付账款减少");
        JournalEntryLine line4 = new JournalEntryLine();
        line4.setJournalEntry(entry2);
        line4.setAccount(bankAccount);
        line4.setDebitAmount(BigDecimal.ZERO);
        line4.setCreditAmount(new BigDecimal("30000.00"));
        line4.setDescription("银行存款减少");
        entry2.setLines(Arrays.asList(line3, line4));
        entry2.setStatus(JournalEntry.EntryStatus.POSTED);
        journalEntryRepository.save(entry2);
        System.out.println("创建分录完成");

        // 8. 创建采购订单
        PurchaseOrder po1 = new PurchaseOrder();
        po1.setOrderNumber("PO001");
        po1.setSupplier(supplier1);
        po1.setOrderDate(LocalDate.now().minusDays(7));
        PurchaseOrderItem item1 = new PurchaseOrderItem();
        item1.setPurchaseOrder(po1);
        item1.setDescription("商品A");
        item1.setQuantity(new BigDecimal("100"));
        item1.setUnitPrice(new BigDecimal("50.00"));
        item1.setAmount(new BigDecimal("5000.00"));
        item1.setAccount(inventory);
        PurchaseOrderItem item2 = new PurchaseOrderItem();
        item2.setPurchaseOrder(po1);
        item2.setDescription("商品B");
        item2.setQuantity(new BigDecimal("50"));
        item2.setUnitPrice(new BigDecimal("80.00"));
        item2.setAmount(new BigDecimal("4000.00"));
        item2.setAccount(inventory);
        po1.setItems(Arrays.asList(item1, item2));
        po1.setTotalAmount(new BigDecimal("9000.00"));
        po1.setStatus(PurchaseOrder.OrderStatus.RECEIVED);
        purchaseOrderRepository.save(po1);

        PurchaseOrder po2 = new PurchaseOrder();
        po2.setOrderNumber("PO002");
        po2.setSupplier(supplier2);
        po2.setOrderDate(LocalDate.now().minusDays(3));
        PurchaseOrderItem item3 = new PurchaseOrderItem();
        item3.setPurchaseOrder(po2);
        item3.setDescription("办公用品");
        item3.setQuantity(new BigDecimal("20"));
        item3.setUnitPrice(new BigDecimal("30.00"));
        item3.setAmount(new BigDecimal("600.00"));
        item3.setAccount(operatingExpense);
        po2.setItems(Arrays.asList(item3));
        po2.setTotalAmount(new BigDecimal("600.00"));
        po2.setStatus(PurchaseOrder.OrderStatus.PENDING);
        purchaseOrderRepository.save(po2);
        System.out.println("创建采购订单完成");

        // 9. 创建销售发票
        SalesInvoice invoice1 = new SalesInvoice();
        invoice1.setInvoiceNumber("INV001");
        invoice1.setCustomer(customer1);
        invoice1.setInvoiceDate(LocalDate.now().minusDays(8));
        SalesInvoiceItem invItem1 = new SalesInvoiceItem();
        invItem1.setSalesInvoice(invoice1);
        invItem1.setDescription("商品A");
        invItem1.setQuantity(new BigDecimal("50"));
        invItem1.setUnitPrice(new BigDecimal("80.00"));
        invItem1.setAmount(new BigDecimal("4000.00"));
        invItem1.setAccount(salesRevenue);
        SalesInvoiceItem invItem2 = new SalesInvoiceItem();
        invItem2.setSalesInvoice(invoice1);
        invItem2.setDescription("商品B");
        invItem2.setQuantity(new BigDecimal("30"));
        invItem2.setUnitPrice(new BigDecimal("100.00"));
        invItem2.setAmount(new BigDecimal("3000.00"));
        invItem2.setAccount(salesRevenue);
        invoice1.setItems(Arrays.asList(invItem1, invItem2));
        invoice1.setTotalAmount(new BigDecimal("7000.00"));
        invoice1.setStatus(SalesInvoice.InvoiceStatus.ISSUED);
        invoice1.setJob(job1);
        salesInvoiceRepository.save(invoice1);

        SalesInvoice invoice2 = new SalesInvoice();
        invoice2.setInvoiceNumber("INV002");
        invoice2.setCustomer(customer2);
        invoice2.setInvoiceDate(LocalDate.now().minusDays(2));
        SalesInvoiceItem invItem3 = new SalesInvoiceItem();
        invItem3.setSalesInvoice(invoice2);
        invItem3.setDescription("咨询服务");
        invItem3.setQuantity(new BigDecimal("1"));
        invItem3.setUnitPrice(new BigDecimal("5000.00"));
        invItem3.setAmount(new BigDecimal("5000.00"));
        invItem3.setAccount(otherRevenue);
        invoice2.setItems(Arrays.asList(invItem3));
        invoice2.setTotalAmount(new BigDecimal("5000.00"));
        invoice2.setStatus(SalesInvoice.InvoiceStatus.DRAFT);
        invoice2.setJob(job2);
        salesInvoiceRepository.save(invoice2);
        System.out.println("创建销售发票完成");

        // 10. 创建费用
        Expense expense1 = new Expense();
        expense1.setExpenseNumber("EXP001");
        expense1.setEmployee(employee1);
        expense1.setAccount(travelExpense);
        expense1.setExpenseDate(LocalDate.now().minusDays(6));
        expense1.setAmount(new BigDecimal("1500.00"));
        expense1.setDescription("出差差旅费");
        expense1.setStatus(Expense.ExpenseStatus.APPROVED);
        expenseRepository.save(expense1);

        Expense expense2 = new Expense();
        expense2.setExpenseNumber("EXP002");
        expense2.setEmployee(employee2);
        expense2.setAccount(operatingExpense);
        expense2.setExpenseDate(LocalDate.now().minusDays(4));
        expense2.setAmount(new BigDecimal("800.00"));
        expense2.setDescription("办公用品采购");
        expense2.setStatus(Expense.ExpenseStatus.PENDING);
        expenseRepository.save(expense2);

        Expense expense3 = new Expense();
        expense3.setExpenseNumber("EXP003");
        expense3.setEmployee(employee3);
        expense3.setAccount(salaryExpense);
        expense3.setExpenseDate(LocalDate.now().minusDays(1));
        expense3.setAmount(new BigDecimal("5000.00"));
        expense3.setDescription("员工工资");
        expense3.setStatus(Expense.ExpenseStatus.PAID);
        expenseRepository.save(expense3);
        System.out.println("创建费用完成");

        System.out.println("测试数据初始化完成！");
    }

    private Account createAccount(String code, String name, Account.AccountType type, Account parent) {
        Account account = new Account();
        account.setCode(code);
        account.setName(name);
        account.setType(type);
        account.setParent(parent);
        account.setIsActive(true);
        return accountRepository.save(account);
    }
}

