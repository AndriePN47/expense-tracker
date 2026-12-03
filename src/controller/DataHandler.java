package controller;
import java.util.ArrayList;
import java.io.IOException;
import data.Data;
import storage.FileStorage;

public class DataHandler{
  private ArrayList<Data> listData;
  private final FileStorage storage;

  public DataHandler(FileStorage storage){
    this.storage = storage;
    listData = new ArrayList<Data>();
  }
  public void load() throws IOException{
    this.listData = storage.loadData();
  }

  public void save() throws IOException{
    storage.saveData(this.listData);
  }

  // Validasi input
  private Data validateInputs(String category, String description, String amountText){
    if(category == null || category.isBlank()){
      throw new IllegalArgumentException("Category tidak boleh kosong.");
    }
    
    if(description == null || description.isBlank()){
      throw new IllegalArgumentException("description tidak boleh kosong.");
    }

    double amount = Double.parseDouble(amountText);
    if(amount <= 0){
      throw new IllegalArgumentException("Amount harus lebih dari 0.");
    }

    return new Data(category.trim(), description.trim(), amount);
  }

  // CRUD
  // Create
  public void addData(String category, String description, String amountText){
    Data data = validateInputs(category, description, amountText);
    listData.add(data);
  }

  // Read
  public ArrayList<Data> getListData(){
    return listData;
  }

  // Update
  public void updateData(String id, String category, String description, String amountText){
    Data data = validateInputs(category, description, amountText);

    for(Data item : listData){
      if(item.getId().equals(id)){
        item.setCategory(data.getCategory());
        item.setDescription(data.getDescription());
        item.setAmount(data.getAmount());
        return;
      }
    }

    throw new IllegalArgumentException("ID tidak ditemukan.");
  }

  // Delete
  public void removeData(String id){
    for (Data item : listData){
      if(item.getId().equals(id)){
        listData.remove(item);
        return;
      }
    }
    
    throw new IllegalArgumentException("ID tidak ditemukan.");
  }

}
