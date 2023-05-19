package it.turin.myguido.entity;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.Table;

import org.hibernate.annotations.NamedNativeQuery;
import org.hibernate.annotations.NaturalId;

import it.turin.myguido.payload.response.CityResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@SqlResultSetMapping(
		name = "CityResponseMapping",
		classes = @ConstructorResult(
				targetClass = CityResponse.class,
				columns = {
						@ColumnResult(name = "city_id", type = Long.class),
						@ColumnResult(name = "city_name", type = String.class),
						@ColumnResult(name = "country_name", type = String.class),
						@ColumnResult(name = "country_code", type = String.class),
					}
				)
		)

@NamedNativeQuery(
		name = "City.getCityResponseMapping",
		query = "SELECT "
				+ "c.city_id, "
				+ "c.city_name, "
				+ "co.country_name, "
				+ "co.country_code "
				+ "FROM city c "
				+ "INNER JOIN country co ON co.country_id = c.country_id "
				+ "WHERE REGEXP_LIKE (c.city_name, :pattern, :caseSensitivity)",
				resultSetMapping = "CityResponseMapping"
		)

@Entity
@Table(name = "CITY")
@Getter @Setter @AllArgsConstructor @NoArgsConstructor
public class City {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CITY_ID")
	private Long cityId;
	
	@NaturalId
	@Column(name = "CITY_NAME",nullable = false,unique = true,columnDefinition = "VARCHAR(100)")
	private String cityName;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "COUNTRY_ID",nullable = false)
	private Country country;

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((cityId == null) ? 0 : cityId.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		City other = (City) obj;
		if (cityId == null) {
			if (other.cityId != null)
				return false;
		} else if (!cityId.equals(other.cityId))
			return false;
		return true;
	}

	public City(String cityName, Country country) {
		super();
		this.cityName = cityName;
		this.country = country;
	}
	
	
	
	
}
