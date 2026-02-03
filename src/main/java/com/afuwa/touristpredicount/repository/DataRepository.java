package com.afuwa.touristpredicount.repository;

import com.afuwa.touristpredicount.bean.DataHistories;
import com.afuwa.touristpredicount.bean.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DataRepository extends JpaRepository<Users, Long> {

    @Query(value = "CALL afu.SP_ViewData(:p_email, :p_pwd, null, 1)", nativeQuery = true)
    Users getDataUser(@Param("p_email") String email,
                    @Param("p_pwd") String pwd);

    @Query(value = "CALL afu.SP_ViewData(null, null, null, 2)", nativeQuery = true)
    List<DataHistories> getDataHostories();

    @Query(value = "CALL afu.SP_InsUpStatistic(:p_num_visitor,:p_month_data,:p_year_data,:p_user_id,:p_statistic_id,:p_action_type)", nativeQuery = true)
    String insupData(@Param("p_num_visitor") int numVisitor,
                     @Param("p_month_data") int monthData,
                     @Param("p_year_data") int yearData,
                     @Param("p_user_id") int userId,
                     @Param("p_statistic_id") int statisticId,
                     @Param("p_action_type") int actionType);
}
