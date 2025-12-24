package lk.jiat.gara.service;

import com.google.gson.JsonObject;
import lk.jiat.gara.entity.City;
import lk.jiat.gara.util.AppUtil;
import lk.jiat.gara.util.HibernateUtil;
import org.hibernate.Session;

import java.util.List;

public class CityService {

    public String loadAllCities() {
        JsonObject responseObject = new JsonObject();

        /// city-loading-part-start
        Session hibernateSession = HibernateUtil.getSessionFactory().openSession();
        List<City> cityList = hibernateSession.createQuery("FROM City c", City.class).getResultList();
        responseObject.add("cities", AppUtil.GSON.toJsonTree(cityList));
        hibernateSession.close();
        /// city-loading-part-end

        return AppUtil.GSON.toJson(responseObject);
    }
}
