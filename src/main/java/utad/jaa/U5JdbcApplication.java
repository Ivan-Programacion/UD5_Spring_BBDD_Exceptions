package utad.jaa;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class U5JdbcApplication {

	private final JdbcTemplate jdbcTemplate;

	public class Cliente {
		@Override
		public String toString() {
			return "Cliente [id=" + id + ", nombre=" + nombre + ", apellido=" + apellido + "]";
		}

		int id;
		String nombre;
		String apellido;

		public Cliente(int id, String nombre, String apellido) {
			this.id = id;
			this.nombre = nombre;
			this.apellido = apellido;
		}

		public int getId() {
			return id;
		}

		public String getNombre() {
			return nombre;
		}

		public String getApellido() {
			return apellido;
		}

	}

	public class ClienteMapper implements RowMapper<Cliente> { // también podemos usar un ResultSetExtractor
		public Cliente mapRow(ResultSet rs, int rowNum) throws SQLException {
			Cliente c = new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("apellido"));
			return c;
		} // este método recibirá cada fila devuelta por la query
	}

	public class ExtractorCliente implements ResultSetExtractor<List<Cliente>> {
		public List<Cliente> extractData(ResultSet rs) throws SQLException {
			List<Cliente> l = new ArrayList<>();
			while (rs.next()) {
				Cliente c = new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("apellido"));
				l.add(c);
			}
			return l;
		} // este método procesa todo el ResultSet
	}

	public U5JdbcApplication(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public static void main(String[] args) {
		SpringApplication.run(U5JdbcApplication.class, args);
	}

	@GetMapping("/crear")
	public String crearTabla() {
		jdbcTemplate.execute("DROP TABLE IF EXISTS clientes");
		jdbcTemplate.execute("CREATE TABLE clientes (" + "id SERIAL, nombre VARCHAR(60), apellido VARCHAR(60))");
		// CREATE TABLE `clientes` (
		// `id` INT NOT NULL AUTO_INCREMENT,
		// `nombre` VARCHAR(50) NOT NULL,
		// `apellido` VARCHAR(40) NULL,
		// PRIMARY KEY (`id`)
		// )
		return ("Hecho!");
	}

	@GetMapping("/listar")
	public List<Cliente> buscar() {
		return jdbcTemplate.query("select * from clientes", new ClienteMapper());
	}

	@GetMapping("/listar2")
	public List<Cliente> buscar2() {
		return jdbcTemplate.query("select * from clientes", new ExtractorCliente());
	}

	@GetMapping("/meter")
	public int insertar(@RequestParam(value = "nombre", defaultValue = "-") String name,
			@RequestParam(value = "apellido", defaultValue = "-") String surname) {
		return jdbcTemplate.update("insert into clientes values (?,?,?)", 0, name, surname);
	}

	@GetMapping("/borrar/{unId}")
	public int borrar(@PathVariable Long unId) {
		return jdbcTemplate.update("delete from clientes where id=?", unId);
	}
}
