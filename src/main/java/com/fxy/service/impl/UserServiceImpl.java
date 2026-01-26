package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.UserMapper;
import com.fxy.pojo.User;
import com.fxy.service.UserService;
import com.fxy.util.Md5;
import com.fxy.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.UUID;

//用户的业务层
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    //登录
    public ResponseDTO login(String loginKey, String pwd) {
        User user = userMapper.login(loginKey, pwd);
        if(user != null) {
            return ResponseDTO.success(user);
        }
        return ResponseDTO.error("账号或密码错误");
    }
    //注册
    public ResponseDTO register(UserVO userVO) {
        if(userVO==null){
            return ResponseDTO.error("参数不能为空");
        }
        if (!StringUtils.hasText(userVO.getPhone())) {
            return ResponseDTO.error("手机号不能为空");
        }
        if (!StringUtils.hasText(userVO.getPwd())) {
            return ResponseDTO.error("密码不能为空");
        }
        if (!StringUtils.hasText(userVO.getConfirmPwd())) {
            return ResponseDTO.error("请确认密码");
        }
        // 2. 密码一致性校验
        if (!userVO.getPwd().equals(userVO.getConfirmPwd())) {
            return ResponseDTO.error("两次密码不一致");
        }
        // 3. 手机号唯一性校验
        User existByPhone = userMapper.selectByPhone(userVO.getPhone());
        if (existByPhone != null) {
            return ResponseDTO.error("手机号已注册");
        }
        //4. 账号唯一性校验（如果填写了账号）
        if (StringUtils.hasText(userVO.getAccount())) {
            User existByAccount = userMapper.selectByAccount(userVO.getAccount());
            if (existByAccount != null) {
                return ResponseDTO.error("账号已存在");
            }
        }
        // 5. 密码加密（与你登录逻辑一致）
        String pwdMd5 = Md5.getString(userVO.getPwd());
        // 6. 写入数据库
        int res = userMapper.insert(
                userVO.getAccount(),
                userVO.getPhone(),
                pwdMd5,
                userVO.getRealName(),
                userVO.getNickname()
        );
        if (res > 0) {
            return ResponseDTO.success();
        }
        return ResponseDTO.error("注册失败");
    }
    //改密码
    @Override
    public ResponseDTO changePassword(Integer id, String oldPwd, String newPwd) {
        if (id == null) {
            return ResponseDTO.error("用户id不能为空");
        }
        if (!StringUtils.hasText(oldPwd)) {
            return ResponseDTO.error("旧密码不能为空");
        }
        if (!StringUtils.hasText(newPwd)) {
            return ResponseDTO.error("新密码不能为空");
        }
        // 1. 查询用户是否存在
        HashMap<String, Object> dbUser = userMapper.getById(id);
        if (dbUser == null) {
            return ResponseDTO.error("用户不存在");
        }
        // 2. 校验旧密码（转 MD5 再比）
        String oldPwdMd5 = Md5.getString(oldPwd);
        int ok = userMapper.checkOldPassword(id, oldPwdMd5);
        if (ok <= 0) {
            return ResponseDTO.error("旧密码不正确");
        }
        // 3. 更新新密码
        String newPwdMd5 = Md5.getString(newPwd);
        int updated = userMapper.updatePassword(id, newPwdMd5);
        if (updated <= 0) {
            return ResponseDTO.error("修改失败");
        }
        return ResponseDTO.success("修改成功");
    }

    @Override
    public ResponseDTO updateProfile(UserVO vo) {
        if (vo == null || vo.getId() == null) {
            return ResponseDTO.error("用户id不能为空");
        }
        // 至少改一项
        boolean hasAny =
                StringUtils.hasText(vo.getNickname())
                        || StringUtils.hasText(vo.getRealName())
                        || StringUtils.hasText(vo.getAvatarUrl());
        if (!hasAny) {
            return ResponseDTO.error("请至少修改一项资料");
        }
        // 校验用户存在
        HashMap<String, Object> dbUser = userMapper.getById(vo.getId());
        if (dbUser == null) {
            return ResponseDTO.error("用户不存在");
        }
        Object isDeletedObj = dbUser.get("isDeleted") != null ? dbUser.get("isDeleted") : dbUser.get("is_deleted");
        if (isDeletedObj != null && Integer.parseInt(isDeletedObj.toString()) == 1) {
            return ResponseDTO.error("用户已被删除");
        }
        int updated = userMapper.updateProfile(vo);
        if (updated <= 0) {
            return ResponseDTO.error("修改失败");
        }
        // 返回最新资料（可选，但前端很方便）
        UserVO newest = userMapper.getProfileById(vo.getId());
        return ResponseDTO.success(newest);
    }

    @Override
    public ResponseDTO uploadAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseDTO.error("请选择要上传的头像");
        }
        // 1) 校验类型
        String original = file.getOriginalFilename();
        String suffix = "";
        if (original != null && original.contains(".")) {
            suffix = original.substring(original.lastIndexOf(".")).toLowerCase();
        }
        if (!(suffix.equals(".jpg") || suffix.equals(".jpeg") || suffix.equals(".png") || suffix.equals(".gif"))) {
            return ResponseDTO.error("仅支持 jpg/jpeg/png/gif");
        }
        // 2) 校验大小（2MB）
        long max = 2L * 1024 * 1024;
        if (file.getSize() > max) {
            return ResponseDTO.error("头像不能超过2MB");
        }
        // 3) 生成文件名
        String filename = UUID.randomUUID().toString().replace("-", "") + suffix;
        // 4) 保存目录：项目运行目录/upload/avatar/
        // 必须与 WebConfig 的 addResourceLocations("file:" + basePath) 对齐
        String saveDir = System.getProperty("user.dir") + "/upload/avatar/";
        File dir = new File(saveDir);
        if (!dir.exists()) dir.mkdirs();
        try {
            File dest = new File(dir, filename);
            file.transferTo(dest);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseDTO.error("上传失败");
        }
        // 5) 返回可访问路径（由 WebConfig 映射出来）
        String url = "/upload/avatar/" + filename;
        Map<String, Object> data = new HashMap<>();
        data.put("avatarUrl", url);
        return ResponseDTO.success(data);
    }

    @Override
    public ResponseDTO page(UserVO vo) {
        Integer currentPage = (vo.getCurrentPage() == null || vo.getCurrentPage() < 1) ? 1 : vo.getCurrentPage();
        Integer pageSize = (vo.getPageSize() == null || vo.getPageSize() < 1) ? 10 : vo.getPageSize();
        int start = (currentPage - 1) * pageSize;

        Integer total = userMapper.queryUserCount(vo);
        java.util.List<UserVO> list = userMapper.list(vo, start, pageSize);

        java.util.HashMap<String, Object> data = new java.util.HashMap<>();
        data.put("total", total == null ? 0 : total);
        data.put("list", list);
        return ResponseDTO.success(data);
    }

    @Override
    public ResponseDTO updateStatus(Long id, Integer status) {
        if (id == null || status == null) return ResponseDTO.error("参数错误");
        int rows = userMapper.updateStatus(id, status);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("更新失败");
    }

    @Override
    public ResponseDTO delete(Long id) {
        if (id == null) return ResponseDTO.error("参数错误");
        int rows = userMapper.delete(id);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("删除失败");
    }

    @Override
    public ResponseDTO updateByAdmin(UserVO vo) {
        if (vo == null || vo.getId() == null) return ResponseDTO.error("参数错误");
        int rows = userMapper.updateByAdmin(vo);
        return rows > 0 ? ResponseDTO.success() : ResponseDTO.error("修改失败");
    }

}
