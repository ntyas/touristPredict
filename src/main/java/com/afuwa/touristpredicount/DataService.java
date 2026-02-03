package com.afuwa.touristpredicount;

import com.afuwa.touristpredicount.bean.DataHistories;
import com.afuwa.touristpredicount.bean.Users;
import com.afuwa.touristpredicount.repository.DataRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import java.sql.Types;
import java.util.List;
import java.util.Map;

@Service
public class DataService {
    @Autowired
    private DataRepository userRepository;

    @Transactional
    public Users getDataUser(String email, String password){
        Users usr = userRepository.getDataUser(email, password);
        return usr;
    }

    @Transactional
    public List<DataHistories> getDataHostories(){
        return userRepository.getDataHostories();
    }

    @Transactional
    public String insupData (int numVisitor, int monthData, int yearData, int userId, int statisticId, int actionType) {
        String result = "";
        try {
            result = userRepository.insupData(numVisitor, monthData, yearData, userId, statisticId, actionType);
        } catch (Exception e) {
            return e.getMessage();
        }
        return result;
    }

    //untuk insup mysql
    private final JdbcTemplate jdbcTemplate;
    public DataService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    public String executeStatisticProcedure(
            int numVisitor,
            int monthData,
            int yearData,
            int userId,
            Integer statisticId,
            int actionType)
    {

        SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                .withProcedureName("SP_InsUpStatistic");

        call.addDeclaredParameter(
                new SqlOutParameter("p_status_message", Types.VARCHAR));

        // 3. Masukkan 6 Parameter IN
        MapSqlParameterSource in = new MapSqlParameterSource()
                .addValue("p_num_visitor", numVisitor)
                .addValue("p_month_data", monthData)
                .addValue("p_year_data", yearData)
                .addValue("p_user_id", userId)
                .addValue("p_statistic_id", statisticId)
                .addValue("p_action_type", actionType);

        // 4. Eksekusi SP dan Tangkap Hasilnya
        Map<String, Object> out = call.execute(in);

        // 5. Kembalikan nilai dari parameter OUT
        String outputMessage = (String) out.get("p_status_message");

        return outputMessage;
    }
}

