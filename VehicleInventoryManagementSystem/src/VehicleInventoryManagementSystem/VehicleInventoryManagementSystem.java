package VehicleInventoryManagementSystem;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.regex.Pattern;

// Vehicle model class to hold individual record properties
class Vehicle {
	private String numberPlate, brand, model, type;
	private double price;
	private int seats;
	
	public Vehicle(String numberPlate, String brand, String model, String type, double price, int seats) {
		this.numberPlate = numberPlate;
		this.brand = brand;
		this.model = model;
		this.type = type;
		this.price = price;
		this.seats = seats;
	}
	
	public String getNumberPlate() { return numberPlate; }
	public String getBrand() { return brand; }
	public String getModel() { return model; }
	public String getType() { return type; }
	public double getPrice() { return price; }
	public int getSeats() { return seats; }
}

// Handles reading from and writing to the text file storage
class FileManager {
	
	private static final String FILE_NAME = "src/VehicleInventoryManagementSystem/vehicles.txt";
	
	// Writes the current table rows out to text file
	public static void saveData(DefaultTableModel model, Component parent) {
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME));
			
			int rowCount = model.getRowCount();
			int colCount = model.getColumnCount();
			
			for (int i = 0; i < rowCount; i++) {
				StringBuilder sb = new StringBuilder();
				for (int j = 0; j < colCount; j++) {
					sb.append(model.getValueAt(i, j).toString());
					if (j < colCount - 1) { sb.append(","); }
				}
				bw.write(sb.toString());
				bw.newLine();
			}
			bw.close();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(parent, "File Write Error: " + e.getMessage());
		}
	}
	
	// Loads records from file on startup, or populates defaults if file is missing
	public static void loadData(DefaultTableModel model, Component parent) {
		File file = new File(FILE_NAME);
		if (!file.exists()) {
			model.addRow(new Object[] { "ABC-123", "Toyota", "Corolla", "Car", "18500", "5" });
			model.addRow(new Object[] { "BIK-101", "Yamaha", "R15", "Bike", "3500", "2" });
			saveData(model, parent);
			return;
		}
		
		try {
			BufferedReader br = new BufferedReader(new FileReader(file));
			String line;
			while ((line = br.readLine()) != null) {
				String[] rowData = line.split(",");
				if (rowData.length == 6) { model.addRow(rowData); }
			}
			br.close();
		} catch (IOException e) {
			JOptionPane.showMessageDialog(parent, "File Read Error: " + e.getMessage());
		}
	}
}

// Main application frame containing UI components and event handlers
public class VehicleInventoryManagementSystem extends JFrame implements ActionListener {
	
	JTextField numberPlate = new JTextField();
	JTextField brand = new JTextField();
	JTextField modelText = new JTextField();
	JTextField price = new JTextField();
	JTextField seats = new JTextField();
	JTextField search = new JTextField(20);
	JRadioButton car = new JRadioButton("Car", true);
	JRadioButton bike = new JRadioButton("Bike");
	JButton add = new JButton("Add");
	JButton edit = new JButton("Edit");
	JButton remove = new JButton("Remove");
	JTable table;
	DefaultTableModel model;
	TableRowSorter<DefaultTableModel> sorter;
	ButtonGroup group = new ButtonGroup();

	// Sets up window dimensions, panels, listeners and loads initial data
	public VehicleInventoryManagementSystem() {
		setTitle("Vehicle Inventory Management System");
		setSize(1000, 650);
		setMinimumSize(new Dimension(800, 500));
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		JPanel root = new JPanel(new BorderLayout(0, 12));
		root.setBorder(new EmptyBorder(15, 15, 15, 15));
		root.add(buildTop(), BorderLayout.NORTH);
		root.add(buildTable(), BorderLayout.CENTER);
		setContentPane(root);
		add.addActionListener(this);
		edit.addActionListener(this);
		remove.addActionListener(this);
		FileManager.loadData(model, this);
		setVisible(true);
	}

	// Combines header, input form, and action buttons into top panel
	private JPanel buildTop() {
		JPanel top = new JPanel(new BorderLayout(0, 10));
		top.add(buildHeader(), BorderLayout.NORTH);
		top.add(buildForm(), BorderLayout.CENTER);
		top.add(buildButtons(), BorderLayout.SOUTH);
		return top;
	}

	// Creates top title bar along with live search input
	private JPanel buildHeader() {
		JPanel header = new JPanel(new BorderLayout());
		JLabel title = new JLabel("VEHICLE INVENTORY MANAGEMENT SYSTEM");
		title.setFont(new Font("Arial", Font.BOLD, 22));
		JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		searchPanel.add(new JLabel("Search:"));
		searchPanel.add(search);
		header.add(title, BorderLayout.WEST);
		header.add(searchPanel, BorderLayout.EAST);
		return header;
	}

	// Builds form layout for entering vehicle details
	private JPanel buildForm() {
		JPanel form = new JPanel(new GridBagLayout());
		form.setBorder(new TitledBorder("Vehicle Details"));
		group.add(car);
		group.add(bike);
		JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		typePanel.add(car);
		typePanel.add(bike);
		put(form, "Number Plate:", numberPlate, 0, 0);
		put(form, "Brand:", brand, 1, 0);
		put(form, "Model:", modelText, 2, 0);
		put(form, "Type:", typePanel, 0, 1);
		put(form, "Price ($):", price, 1, 1);
		put(form, "Seats:", seats, 2, 1);
		return form;
	}

	// Helper to position form labels and fields using GridBag constraints
	private void put(JPanel p, String label, JComponent c, int col, int row) {
		GridBagConstraints g = new GridBagConstraints();
		g.insets = new Insets(8, 10, 8, 10);
		g.fill = GridBagConstraints.HORIZONTAL;
		g.anchor = GridBagConstraints.WEST;
		g.gridy = row;
		g.gridx = col * 2;
		g.weightx = 0;
		JLabel l = new JLabel(label);
		l.setFont(new Font("Arial", Font.BOLD, 13));
		p.add(l, g);
		g.gridx = col * 2 + 1;
		g.weightx = 1;
		p.add(c, g);
	}

	// Configures bottom action buttons with custom colors and sizes
	private JPanel buildButtons() {
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		Dimension size = new Dimension(120, 32);
		remove.setPreferredSize(size);
		edit.setPreferredSize(size);
		add.setPreferredSize(size);
		buttons.add(remove);
		buttons.add(edit);
		buttons.add(add);
		remove.setForeground(Color.RED);
		edit.setForeground(new Color(0, 130, 100));
		add.setForeground(new Color(0, 150, 50));
		return buttons;
	}

	// Initializes table, sorter, mouse click listener for selection, and key listener for search
	private JScrollPane buildTable() {
		model = new DefaultTableModel(new String[] { "Number Plate", "Brand", "Model", "Type", "Price ($)", "Seats" }, 0) {
			public boolean isCellEditable(int r, int c) { return false; }
		};
		table = new JTable(model);
		table.setRowHeight(24);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		sorter = new TableRowSorter<>(model);
		table.setRowSorter(sorter);
		table.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				int r = table.getSelectedRow();
				if (r == -1) return;
				int mr = table.convertRowIndexToModel(r);
				numberPlate.setText(model.getValueAt(mr, 0).toString());
				brand.setText(model.getValueAt(mr, 1).toString());
				modelText.setText(model.getValueAt(mr, 2).toString());
				if (model.getValueAt(mr, 3).equals("Car")) { car.setSelected(true); } 
				else { bike.setSelected(true); }
				price.setText(model.getValueAt(mr, 4).toString());
				seats.setText(model.getValueAt(mr, 5).toString());
			}
		});
		search.addKeyListener(new KeyAdapter() {
			public void keyReleased(KeyEvent e) {
				String t = search.getText();
				if (t.isEmpty()) { sorter.setRowFilter(null); } 
				else { sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(t))); }
			}
		});
		return new JScrollPane(table);
	}

	// Resets input fields and clears table selection
	private void clearFields() {
		numberPlate.setText("");
		brand.setText("");
		modelText.setText("");
		price.setText("");
		seats.setText("");
		car.setSelected(true);
		table.clearSelection();
	}

	// Handles button click actions for adding, editing, and removing vehicle records
	public void actionPerformed(ActionEvent e) {
		String vehicleType = "Car";
		if (bike.isSelected()) { vehicleType = "Bike"; }
		
		double vehiclePrice = 0;
		int vehicleSeats = 0;
		
		// Validates numeric inputs and guards against negative numbers
		try {
			if (!price.getText().trim().isEmpty()) {
				vehiclePrice = Double.parseDouble(price.getText().trim());
				if (vehiclePrice < 0) {
					JOptionPane.showMessageDialog(this, "Price cannot be negative!");
					return;
				}
			}
			
			if (!seats.getText().trim().isEmpty()) {
				vehicleSeats = Integer.parseInt(seats.getText().trim());
				if (vehicleSeats < 0) {
					JOptionPane.showMessageDialog(this, "Seats cannot be negative!");
					return;
				}
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Please enter valid numbers for Price and Seats!");
			return;
		}

		Vehicle v = new Vehicle(numberPlate.getText(), brand.getText(), modelText.getText(), vehicleType, vehiclePrice, vehicleSeats);
		Object[] row = { v.getNumberPlate(), v.getBrand(), v.getModel(), v.getType(), v.getPrice(), v.getSeats() };
		int sel = table.getSelectedRow();
		
		if (e.getSource() == add) {
			if (v.getNumberPlate().trim().isEmpty() || v.getBrand().trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "Please fill required fields!");
				return;
			}
			model.addRow(row);
			FileManager.saveData(model, this);
			clearFields();
		} else if (e.getSource() == edit) {
			if (sel == -1) {
				JOptionPane.showMessageDialog(this, "Please select a row from the table to edit!");
				return;
			}
			int r = table.convertRowIndexToModel(sel);
			for (int i = 0; i < row.length; i++) { model.setValueAt(row[i], r, i); }
			FileManager.saveData(model, this);
			clearFields();
		} else if (e.getSource() == remove) {
			if (sel == -1) {
				JOptionPane.showMessageDialog(this, "Please select a row from the table to remove!");
				return;
			}
			model.removeRow(table.convertRowIndexToModel(sel));
			FileManager.saveData(model, this);
			clearFields();
		}
	}

	// Application entry point running on Event Dispatch Thread
	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() { new VehicleInventoryManagementSystem(); }
		});
	}
}