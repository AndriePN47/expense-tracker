package data;
import java.util.UUID;


public class Data{

  private String id;
  private String category;
  private String description;
  private double amount;

  public Data(String category, String description, double amount){
    this.id = UUID.randomUUID().toString();
    this.category = category;
    this.description = description;
    this.amount = amount;
  }


  public Data(String id, String category, String description, double amount){
    this.id = UUID.randomUUID().toString();
    this.category = category;
    this.description = description;
    this.amount = amount;
  }

  // Getter
  public String getId(){
    return id;
  }
  
  public String getCategory(){
    return category;
  }

  public String getDescription(){
    return description;
  }
  
  public double getAmount(){
    return amount;
  }

  // Setter
  public void setCategory(String category){
    this.category = category;
  }

  public void setDescription(String description){
    this.description = description;
  }

  public void setAmount(double amount){
    this.amount = amount;
  }
}
