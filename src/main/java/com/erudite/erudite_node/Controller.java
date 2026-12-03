package com.erudite.erudite_node;

import com.erudite.erudite_node.dev_db.DevInterface;
import com.erudite.erudite_node.dev_db.DevRepo;
import com.erudite.erudite_node.dev_db.Pod;
import com.erudite.erudite_node.management.Director;
import com.erudite.erudite_node.model.Instance;
import com.erudite.erudite_node.model.InstanceTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import static okhttp3.RequestBody.*;

import org.apache.catalina.core.ApplicationContext;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestBody;

import static org.springframework.web.bind.annotation.RequestBody.*;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@RestController
public class Controller {

}