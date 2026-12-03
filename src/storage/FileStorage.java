package storage;
import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import data.Data;

public class FileStorage{
  private final Path filePath;
  
  public FileStorage() {
    this("data/history.csv");
  }

  public FileStorage(String path) {
    this.filePath = Paths.get(path);
  }

  public ArrayList<Data> loadData() throws IOException{
    ArrayList<Data> listData = new ArrayList<Data>();

    if(!Files.exists(filePath)){
      return listData;
    }

    try (BufferedReader reader = Files.newBufferedReader(filePath)) {
      String line;
      while((line = reader.readLine()) != null){
        if(line.isBlank()){
          continue;
        }

        String[] parts = line.split(",");

        if(parts.length == 4){
          String id = parts[0].trim();
          String category = parts[1].trim();
          String description = parts[2].trim();
          double amount = Double.parseDouble(parts[3].trim());
          
          listData.add(new Data(id, category, description, amount));
        }
      }
    }

    catch (NumberFormatException e){
      throw new IOException("Corrupted numeric value found in file.", e);
    }

    return listData;
  }
  
  public void saveData(ArrayList<Data> listData) throws IOException{
    if(filePath.getParent() != null) {
      Files.createDirectories(filePath.getParent());
    }

    try (BufferedWriter writer = Files.newBufferedWriter(filePath)){
      for (Data item : listData){
        // description tidak langsung getDescription() untuk jaga-jaga jika deksripsi mengandung koma
        String description = item.getDescription().replace(",", " ");
        String row = String.join(",", item.getId(), item.getCategory(), description, String.valueOf(item.getAmount()));
        writer.write(row);
        writer.newLine();
      }
    }
  }

}
