package com.campus.secondhand.mapper;

import com.campus.secondhand.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface UserMapper {
    int deleteByPrimaryKey(Long id);

    int insert(User record);

    int insertSelective(User record);

    User selectByAccountNumber(@Param("accountNumber") String accountNumber);

    User selectByLoginIdentifier(@Param("identifier") String identifier);

    User selectByCampusEmail(@Param("campusEmail") String campusEmail);

    User selectByStudentNo(@Param("studentNo") String studentNo);

    User selectByIdWithPassword(@Param("id") Long id);

    User selectByPrimaryKey(Long id);

    Long selectByUserName(String nickname);

    List<User> getUserList();

    List<User> findUserByList(List<Long> idList);

    List<User> getNormalUser(int begin, int nums);

    List<User> getBanUser(int begin, int nums);

    List<User> getUserByNumber(String searchValue, int mode);

    List<User> selectVerifyList(@Param("authStatus") Integer authStatus, @Param("begin") int begin, @Param("nums") int nums);

    int countVerifyList(@Param("authStatus") Integer authStatus);

    int countNormalUser();

    int countBanUser();

    int countTotalUser();

    int countUsersByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    int countActiveUsers(@Param("startDate") Date startDate);

    int updateByPrimaryKeySelective(User record);

    int updateByPrimaryKey(User record);

    int updatePasswordById(@Param("newPassword") String newPassword, @Param("id") Long id);

    int adjustCreditScore(@Param("userId") Long userId, @Param("delta") int delta);
}
