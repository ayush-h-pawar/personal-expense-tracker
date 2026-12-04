package com.ayush.expense.service;
import com.ayush.expense.entity.*; import com.ayush.expense.repository.*; import com.ayush.expense.dto.Forms;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.*; import java.math.BigDecimal; import java.time.*;
@Service @Transactional public class LedgerService {
 private final EntryRepository entries;private final CategoryRepository categories;private final BudgetRepository budgets;
 public LedgerService(EntryRepository e,CategoryRepository c,BudgetRepository b){entries=e;categories=c;budgets=b;}
 public List<Category> categories(Long u){return categories.findByUserIdOrderByName(u);}
 public Category category(Long id,Long u){return categories.findByIdAndUserId(id,u).orElseThrow(()->new IllegalArgumentException("Category not found."));}
 public void addCategory(Long u,String name){if(name==null||name.isBlank()||name.trim().length()>60)throw new IllegalArgumentException("Category name must contain 1–60 characters.");if(categories.existsByUserIdAndNameIgnoreCase(u,name.trim()))throw new IllegalArgumentException("That category already exists.");Category c=new Category();c.setUserId(u);c.setName(name.trim());categories.save(c);}
 public Entry entry(Long id,Long u){return entries.findByIdAndUserId(id,u).orElseThrow(()->new IllegalArgumentException("Transaction not found."));}
 public void save(Long u,Forms.Transaction f){category(f.categoryId,u);Entry e=f.id==null?new Entry():entry(f.id,u);e.setUserId(u);e.setCategoryId(f.categoryId);e.setAmount(f.amount);e.setDate(f.date);e.setType(f.type);e.setPaymentMethod(f.paymentMethod);e.setNotes(f.notes);entries.save(e);}
 public void delete(Long u,Long id){entries.delete(entry(id,u));}
 public List<Entry> all(Long u){return entries.findByUserIdOrderByDateDescIdDesc(u);}
 public List<Entry> filter(Long u,String q,String type,Long cat,LocalDate from,LocalDate to,String payment,String sort){Map<Long,String> names=new HashMap<>();categories(u).forEach(c->names.put(c.getId(),c.getName()));String term=q==null?"":q.toLowerCase(Locale.ROOT);Comparator<Entry> cmp=switch(sort==null?"":sort){case "oldest"->Comparator.comparing(Entry::getDate).thenComparing(Entry::getId);case "amount"->Comparator.comparing(Entry::getAmount).reversed();default->Comparator.comparing(Entry::getDate).thenComparing(Entry::getId).reversed();};return all(u).stream().filter(e->type==null||type.isBlank()||type.equals(e.getType())).filter(e->cat==null||cat.equals(e.getCategoryId())).filter(e->from==null||!e.getDate().isBefore(from)).filter(e->to==null||!e.getDate().isAfter(to)).filter(e->payment==null||payment.isBlank()||payment.equals(e.getPaymentMethod())).filter(e->((e.getNotes()==null?"":e.getNotes())+" "+names.get(e.getCategoryId())).toLowerCase(Locale.ROOT).contains(term)).sorted(cmp).toList();}
 public BigDecimal sum(List<Entry> list,String type){return list.stream().filter(e->type.equals(e.getType())).map(Entry::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);}
 public List<Budget> budgets(Long u){return budgets.findByUserIdOrderByMonthDesc(u);}
 public void budget(Long u,Forms.BudgetForm f){if(f.categoryId!=null)category(f.categoryId,u);Budget b=budgets(u).stream().filter(x->x.getMonth().equals(f.month)&&Objects.equals(x.getCategoryId(),f.categoryId)).findFirst().orElseGet(Budget::new);b.setUserId(u);b.setCategoryId(f.categoryId);b.setMonth(f.month);b.setAmount(f.amount);budgets.save(b);}
 public void deleteBudget(Long u,Long id){budgets.delete(budgets.findByIdAndUserId(id,u).orElseThrow(()->new IllegalArgumentException("Budget not found.")));}
 public BigDecimal spent(Long u,Budget b){return sum(all(u).stream().filter(e->YearMonth.from(e.getDate()).toString().equals(b.getMonth())&&(b.getCategoryId()==null||b.getCategoryId().equals(e.getCategoryId()))).toList(),"EXPENSE");}
 public static String csvCell(String value){String s=value==null?"":value; if((!s.stripLeading().isEmpty() && "=+@-".indexOf(s.stripLeading().charAt(0))>=0))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
}
